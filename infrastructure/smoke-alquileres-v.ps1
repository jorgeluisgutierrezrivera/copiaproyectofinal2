# ============================================================
#  smoke-alquileres-v.ps1 — E2E del Módulo 05 (Alquileres de vehículo)
#  Recorre el ciclo: reservar -> entregar -> completar, con cargos
#  automáticos, contrato y sincronización de estado/kilometraje del
#  vehículo a través de Traefik (:80) con token real de Keycloak.
#  Uso:  pwsh infrastructure/smoke-alquileres-v.ps1   (stack levantada)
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

# 1) Insumos: un vehículo disponible y un cliente activo
$veh = (Invoke-RestMethod -Uri "$base/vehiculos?estado=disponible&size=1" -Headers $h).content[0]
$cli = (Invoke-RestMethod -Uri "$base/clientes?estado=activo&size=1" -Headers $h).content[0]
Add-Result "Insumos (vehículo + cliente)" ($veh -and $cli) "veh $($veh.placa) / cli $($cli.nombre)"

# 2) Reservar (estado=reservado, total estimado calculado; vehículo -> en_alquiler)
$reserva = @{ clienteId=$cli.id; vehiculoId=$veh.id; fechaInicio='2026-08-01'; fechaFinPrevista='2026-08-06' } | ConvertTo-Json
$alq = Invoke-RestMethod -Method Post -Uri "$base/alquileres-vehiculo" -Headers $hj -Body $reserva
Add-Result "Reservar (201, reservado, total)" `
  ($alq.estado -eq 'reservado' -and [decimal]$alq.totalEstimado -gt 0) `
  "estado=$($alq.estado) totalEstimado=$($alq.totalEstimado)"
$id = $alq.id

$vehTrasReserva = Invoke-RestMethod -Uri "$base/vehiculos/$($veh.id)" -Headers $h
Add-Result "Vehículo -> en_alquiler tras reservar" ($vehTrasReserva.estado -eq 'en_alquiler') "estado=$($vehTrasReserva.estado)"

# 3) Entregar (reservado -> activo)
$entrega = @{ kmSalida=0; combustibleSalida=1.0 } | ConvertTo-Json
$ent = Invoke-RestMethod -Method Post -Uri "$base/alquileres-vehiculo/$id/entregar" -Headers $hj -Body $entrega
Add-Result "Entregar (activo)" ($ent.estado -eq 'activo') "estado=$($ent.estado)"

# 4) Completar (devolución con km alto -> cargo automático; activo -> completado)
$dev = @{ kmRetorno=8000; combustibleRetorno=0.5; fechaFinReal='2026-08-06' } | ConvertTo-Json
$comp = Invoke-RestMethod -Method Post -Uri "$base/alquileres-vehiculo/$id/completar" -Headers $hj -Body $dev
Add-Result "Completar (completado, total final)" `
  ($comp.estado -eq 'completado' -and [decimal]$comp.totalFinal -ge [decimal]$alq.totalEstimado) `
  "estado=$($comp.estado) totalFinal=$($comp.totalFinal)"

# 5) Cargos automáticos generados
$cargos = Invoke-RestMethod -Uri "$base/alquileres-vehiculo/$id/cargos" -Headers $h
Add-Result "Cargos automáticos" ($cargos.Count -ge 1) "$($cargos.Count) cargo(s): $(( $cargos | ForEach-Object { $_.concepto } ) -join ', ')"

# 6) Vehículo liberado y kilometraje sincronizado
$vehFin = Invoke-RestMethod -Uri "$base/vehiculos/$($veh.id)" -Headers $h
Add-Result "Vehículo -> disponible + km sincronizado" `
  ($vehFin.estado -eq 'disponible' -and $vehFin.kilometrajeActual -eq 8000) `
  "estado=$($vehFin.estado) km=$($vehFin.kilometrajeActual)"

# 7) Contrato (201 + nroContrato), y duplicado -> 409
$ct = Invoke-RestMethod -Method Post -Uri "$base/alquileres-vehiculo/$id/contrato" -Headers $hj
$dupCode = 0
try { Invoke-RestMethod -Method Post -Uri "$base/alquileres-vehiculo/$id/contrato" -Headers $hj | Out-Null }
catch { $dupCode = $_.Exception.Response.StatusCode.value__ }
Add-Result "Contrato (nro + duplicado 409)" ($ct.nroContrato -and $dupCode -eq 409) "nro=$($ct.nroContrato) dup=$dupCode"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
