# ============================================================
#  smoke-arrendamientos.ps1 — E2E del Módulo 07 (Arrendamientos)
#  Recorre el ciclo: crear -> cuotas -> pagar -> cargo -> contrato ->
#  inspección -> finalizar, con sincronización del estado del inmueble,
#  a través de Traefik (:80) con token real de Keycloak.
#  Uso:  pwsh infrastructure/smoke-arrendamientos.ps1   (stack levantada)
# ============================================================
$ErrorActionPreference = "Continue"
$base = "http://localhost/api/v1"
$results = @()
function Add-Result($name, $ok, $detail) {
  $script:results += [pscustomobject]@{ Check = $name; OK = ($ok ? "PASS" : "FAIL"); Detalle = $detail }
}

# 0) Token (rental-web, direct grant, admin.demo / super_admin)
$tokBody = @{ grant_type='password'; client_id='rental-web'; username='admin.demo'; password='admin123'; scope='openid' }
$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/realms/alquileres/protocol/openid-connect/token' `
          -ContentType 'application/x-www-form-urlencoded' -Body $tokBody).access_token
Add-Result "Token Keycloak" ([bool]$token) "len $($token.Length)"
$h  = @{ Authorization = "Bearer $token" }
$hj = @{ Authorization = "Bearer $token"; 'Content-Type' = 'application/json' }

# 1) Insumos: cliente activo + inmueble disponible (se crea uno si no hay)
$cli = (Invoke-RestMethod -Uri "$base/clientes?estado=activo&size=1" -Headers $h).content[0]
$inmList = Invoke-RestMethod -Uri "$base/inmuebles?estado=disponible&size=1" -Headers $h
if ($inmList.content.Count -gt 0) {
  $inm = $inmList.content[0]
} else {
  $tipo = (Invoke-RestMethod -Uri "$base/inmuebles/tipos" -Headers $h)[0]
  $nuevo = @{ tipoId=$tipo.id; nombre='[DEMO] Depto E2E'; direccion='Av. Siempre Viva 742'; ciudad='La Paz'; precioMes=3000 } | ConvertTo-Json
  $inm = Invoke-RestMethod -Method Post -Uri "$base/inmuebles" -Headers $hj -Body $nuevo
}
Add-Result "Insumos (cliente + inmueble)" ($cli -and $inm) "cli $($cli.nombre) / inm $($inm.nombre)"

# 2) Crear arrendamiento (Ago–Dic 2026 -> 5 cuotas; inmueble -> arrendado)
$req = @{ clienteId=$cli.id; inmuebleId=$inm.id; fechaInicio='2026-08-01'; fechaFin='2026-12-01'; diaCobro=5 } | ConvertTo-Json
$arr = Invoke-RestMethod -Method Post -Uri "$base/arrendamientos" -Headers $hj -Body $req
Add-Result "Crear (201, activo, canon)" `
  ($arr.estado -eq 'activo' -and [decimal]$arr.canonMensual -gt 0) `
  "estado=$($arr.estado) canon=$($arr.canonMensual)"
$id = $arr.id

$inmTras = Invoke-RestMethod -Uri "$base/inmuebles/$($inm.id)" -Headers $h
Add-Result "Inmueble -> arrendado" ($inmTras.estado -eq 'arrendado') "estado=$($inmTras.estado)"

# 3) Cuotas generadas (5)
$cuotas = Invoke-RestMethod -Uri "$base/arrendamientos/$id/cuotas" -Headers $h
Add-Result "Cuotas generadas (5)" ($cuotas.Count -eq 5) "$($cuotas.Count) cuota(s)"

# 4) Pagar la primera cuota
$pago = Invoke-RestMethod -Method Patch -Uri "$base/arrendamientos/cuotas/$($cuotas[0].id)/pagar" -Headers $hj -Body '{}'
Add-Result "Pagar cuota -> pagada" ($pago.estado -eq 'pagada') "estado=$($pago.estado)"

# 5) Cargo adicional
Invoke-RestMethod -Method Post -Uri "$base/arrendamientos/$id/cargos" -Headers $hj `
  -Body (@{ concepto='Limpieza'; monto=120.0 } | ConvertTo-Json) | Out-Null
$cargos = Invoke-RestMethod -Uri "$base/arrendamientos/$id/cargos" -Headers $h
Add-Result "Cargo adicional" ($cargos.Count -ge 1) "$($cargos.Count) cargo(s)"

# 6) Contrato (ARR-#####) + duplicado 409
$ct = Invoke-RestMethod -Method Post -Uri "$base/arrendamientos/$id/contrato" -Headers $hj
$dup = 0
try { Invoke-RestMethod -Method Post -Uri "$base/arrendamientos/$id/contrato" -Headers $hj | Out-Null }
catch { $dup = $_.Exception.Response.StatusCode.value__ }
Add-Result "Contrato (nro + duplicado 409)" ($ct.nroContrato -and $dup -eq 409) "nro=$($ct.nroContrato) dup=$dup"

# 7) Inspección de entrada
Invoke-RestMethod -Method Post -Uri "$base/arrendamientos/$id/inspecciones" -Headers $hj `
  -Body (@{ tipo='entrada'; fecha='2026-08-01'; condicionGeneral='Buena' } | ConvertTo-Json) | Out-Null
$insp = Invoke-RestMethod -Uri "$base/arrendamientos/$id/inspecciones" -Headers $h
Add-Result "Inspección entrada" ($insp.Count -ge 1) "$($insp.Count) inspección(es)"

# 8) Finalizar -> inmueble disponible
$fin = Invoke-RestMethod -Method Post -Uri "$base/arrendamientos/$id/finalizar" -Headers $hj `
  -Body (@{ motivo='Fin de contrato E2E' } | ConvertTo-Json)
$inmFin = Invoke-RestMethod -Uri "$base/inmuebles/$($inm.id)" -Headers $h
Add-Result "Finalizar + inmueble disponible" `
  ($fin.estado -eq 'finalizado' -and $inmFin.estado -eq 'disponible') `
  "arr=$($fin.estado) inm=$($inmFin.estado)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
