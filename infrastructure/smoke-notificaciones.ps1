# ============================================================
#  smoke-notificaciones.ps1 — E2E del Módulo 09 (Notificaciones)
#  Registra una notificación, la "envía" (simulado), prueba el
#  reenvío (409) y genera recordatorios de cuotas de un arriendo,
#  a través de Traefik (:80) con token real de Keycloak.
#  Uso:  pwsh infrastructure/smoke-notificaciones.ps1   (stack levantada)
# ============================================================
$ErrorActionPreference = "Continue"
$base = "http://localhost/api/v1"
$results = @()
function Add-Result($name, $ok, $detail) {
  $script:results += [pscustomobject]@{ Check = $name; OK = ($ok ? "PASS" : "FAIL"); Detalle = $detail }
}

# 0) Token
$tokBody = @{ grant_type='password'; client_id='rental-web'; username='admin.demo'; password='admin123'; scope='openid' }
$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/realms/alquileres/protocol/openid-connect/token' `
          -ContentType 'application/x-www-form-urlencoded' -Body $tokBody).access_token
Add-Result "Token Keycloak" ([bool]$token) "len $($token.Length)"
$h  = @{ Authorization = "Bearer $token" }
$hj = @{ Authorization = "Bearer $token"; 'Content-Type' = 'application/json' }

# 1) Insumos: cliente activo
$cli = (Invoke-RestMethod -Uri "$base/clientes?estado=activo&size=1" -Headers $h).content[0]
Add-Result "Insumos (cliente)" ([bool]$cli) "cli $($cli.nombre)"

# 2) Registrar notificación (pendiente)
$notifReq = @{ clienteId=$cli.id; canal='email'; asunto='Bienvenida'; mensaje='Gracias por su preferencia.' } | ConvertTo-Json
$notif = Invoke-RestMethod -Method Post -Uri "$base/notificaciones" -Headers $hj -Body $notifReq
Add-Result "Registrar notificación (pendiente)" ($notif.estado -eq 'pendiente') "estado=$($notif.estado)"

# 3) Enviar (simulado -> enviado)
$env = Invoke-RestMethod -Method Post -Uri "$base/notificaciones/$($notif.id)/enviar" -Headers $hj
Add-Result "Enviar (enviado, intentos 1)" ($env.estado -eq 'enviado' -and $env.intentos -eq 1) "estado=$($env.estado) intentos=$($env.intentos)"

# 4) Reenviar -> 409
$reenvio = 0
try { Invoke-RestMethod -Method Post -Uri "$base/notificaciones/$($notif.id)/enviar" -Headers $hj | Out-Null }
catch { $reenvio = $_.Exception.Response.StatusCode.value__ }
Add-Result "Reenviar ya enviada -> 409" ($reenvio -eq 409) "code=$reenvio"

# 5) Recordatorios de cuotas: crear arrendamiento y generar avisos
$inmList = Invoke-RestMethod -Uri "$base/inmuebles?estado=disponible&size=1" -Headers $h
if ($inmList.content.Count -gt 0) {
  $inm = $inmList.content[0]
} else {
  $tipo = (Invoke-RestMethod -Uri "$base/inmuebles/tipos" -Headers $h)[0]
  $inm = Invoke-RestMethod -Method Post -Uri "$base/inmuebles" -Headers $hj `
    -Body (@{ tipoId=$tipo.id; nombre='[DEMO] Depto Notif'; direccion='Av. Siempre Viva'; ciudad='La Paz'; precioMes=1500 } | ConvertTo-Json)
}
$arr = Invoke-RestMethod -Method Post -Uri "$base/arrendamientos" -Headers $hj `
  -Body (@{ clienteId=$cli.id; inmuebleId=$inm.id; fechaInicio='2026-10-01'; fechaFin='2026-12-01'; diaCobro=5 } | ConvertTo-Json)
$recs = Invoke-RestMethod -Method Post -Uri "$base/notificaciones/recordatorios-cuotas" -Headers $hj `
  -Body (@{ arrendamientoId=$arr.id; clienteId=$cli.id; canal='email' } | ConvertTo-Json)
Add-Result "Recordatorios de cuotas (>=1)" ($recs.Count -ge 1) "$($recs.Count) recordatorio(s)"

# 6) Listar notificaciones del cliente
$lista = Invoke-RestMethod -Uri "$base/notificaciones?clienteId=$($cli.id)&size=50" -Headers $h
Add-Result "Listar notificaciones del cliente" ($lista.totalElements -ge 2) "total=$($lista.totalElements)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
