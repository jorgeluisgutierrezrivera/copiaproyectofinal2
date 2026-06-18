# ============================================================
#  smoke-auditoria.ps1 — E2E del Módulo 10 (Auditoría)
#  Registra entradas de auditoría (con datos JSONB), lista con
#  filtro, consulta la línea de tiempo de un registro y el detalle,
#  a través de Traefik (:80) con token real de Keycloak.
#  Uso:  pwsh infrastructure/smoke-auditoria.ps1   (stack levantada)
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
$hj = @{ Authorization = "Bearer $token"; 'Content-Type' = 'application/json' }
$h  = @{ Authorization = "Bearer $token" }

$reg = [guid]::NewGuid().Guid

# 1) Registrar entrada 1 (crear) con datos JSON
$e1 = Invoke-RestMethod -Method Post -Uri "$base/auditoria" -Headers $hj `
  -Body (@{ tabla='clientes'; registroId=$reg; accion='crear'; datosNuevo=@{ estado='activo'; nombre='Demo' }; ipAddress='127.0.0.1' } | ConvertTo-Json)
Add-Result "Registrar entrada 1 (crear)" ($e1.id -and $e1.accion -eq 'crear') "id=$($e1.id.Substring(0,8))"

# 2) Registrar entrada 2 (editar, mismo registro)
$e2 = Invoke-RestMethod -Method Post -Uri "$base/auditoria" -Headers $hj `
  -Body (@{ tabla='clientes'; registroId=$reg; accion='editar'; datosAnt=@{ estado='activo' }; datosNuevo=@{ estado='inactivo' } } | ConvertTo-Json)
Add-Result "Registrar entrada 2 (editar)" ($e2.accion -eq 'editar') "id=$($e2.id.Substring(0,8))"

# 3) Listar con filtro por tabla
$lista = Invoke-RestMethod -Uri "$base/auditoria?tabla=clientes&size=50" -Headers $h
Add-Result "Listar filtro tabla=clientes (>=2)" ($lista.totalElements -ge 2) "total=$($lista.totalElements)"

# 4) Línea de tiempo del registro -> 2 entradas
$timeline = Invoke-RestMethod -Uri "$base/auditoria/registro/clientes/$reg" -Headers $h
Add-Result "Línea de tiempo del registro (=2)" ($timeline.Count -eq 2) "entradas=$($timeline.Count)"

# 5) Detalle: JSONB round-trip
$det = Invoke-RestMethod -Uri "$base/auditoria/$($e2.id)" -Headers $h
Add-Result "Detalle con datos JSONB" ($det.datosNuevo.estado -eq 'inactivo' -and $det.datosAnt.estado -eq 'activo') `
  "ant=$($det.datosAnt.estado) nuevo=$($det.datosNuevo.estado)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
