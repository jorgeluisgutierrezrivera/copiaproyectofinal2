# ============================================================
#  smoke-pagos.ps1 — E2E del Módulo 08 (Pagos)
#  Registra un pago de CUOTA de arrendamiento (que marca la cuota
#  pagada en M07), emite recibo, y anula un segundo pago, a través
#  de Traefik (:80) con token real de Keycloak.
#  Uso:  pwsh infrastructure/smoke-pagos.ps1   (stack levantada)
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

# 1) Insumos: cliente + arrendamiento con cuotas (se crea uno)
$cli = (Invoke-RestMethod -Uri "$base/clientes?estado=activo&size=1" -Headers $h).content[0]
$inmList = Invoke-RestMethod -Uri "$base/inmuebles?estado=disponible&size=1" -Headers $h
if ($inmList.content.Count -gt 0) {
  $inm = $inmList.content[0]
} else {
  $tipo = (Invoke-RestMethod -Uri "$base/inmuebles/tipos" -Headers $h)[0]
  $nuevo = @{ tipoId=$tipo.id; nombre='[DEMO] Depto Pagos'; direccion='Calle Falsa 123'; ciudad='La Paz'; precioMes=2000 } | ConvertTo-Json
  $inm = Invoke-RestMethod -Method Post -Uri "$base/inmuebles" -Headers $hj -Body $nuevo
}
$arrReq = @{ clienteId=$cli.id; inmuebleId=$inm.id; fechaInicio='2026-09-01'; fechaFin='2026-12-01'; diaCobro=5 } | ConvertTo-Json
$arr = Invoke-RestMethod -Method Post -Uri "$base/arrendamientos" -Headers $hj -Body $arrReq
$cuotas = Invoke-RestMethod -Uri "$base/arrendamientos/$($arr.id)/cuotas" -Headers $h
$cuota = $cuotas[0]
Add-Result "Insumos (arrendamiento + cuota)" ($cuota -and $cuota.estado -ne 'pagada') "cuota $($cuota.mes)/$($cuota.anio) estado=$($cuota.estado)"

# 2) Registrar pago de la cuota (procesado)
$pagoReq = @{ clienteId=$cli.id; tipoOrigen='arrendamiento_inmueble'; referenciaId=$cuota.id; tipoPago='cuota'; metodoPago='transferencia'; monto=$cuota.monto } | ConvertTo-Json
$pago = Invoke-RestMethod -Method Post -Uri "$base/pagos" -Headers $hj -Body $pagoReq
Add-Result "Registrar pago de cuota (procesado)" ($pago.estado -eq 'procesado') "estado=$($pago.estado) monto=$($pago.monto)"

# 3) La cuota quedó pagada en M07 (integración)
$cuotasTras = Invoke-RestMethod -Uri "$base/arrendamientos/$($arr.id)/cuotas" -Headers $h
$cuotaTras = $cuotasTras | Where-Object { $_.id -eq $cuota.id }
Add-Result "Cuota marcada pagada en M07" ($cuotaTras.estado -eq 'pagada') "estado=$($cuotaTras.estado)"

# 4) Emitir recibo + duplicado 409
$rec = Invoke-RestMethod -Method Post -Uri "$base/pagos/$($pago.id)/recibo" -Headers $hj
$dup = 0
try { Invoke-RestMethod -Method Post -Uri "$base/pagos/$($pago.id)/recibo" -Headers $hj | Out-Null }
catch { $dup = $_.Exception.Response.StatusCode.value__ }
Add-Result "Recibo (nro + duplicado 409)" ($rec.nroRecibo -and $dup -eq 409) "nro=$($rec.nroRecibo) dup=$dup"

# 5) Registrar un segundo pago y anularlo
$pago2 = Invoke-RestMethod -Method Post -Uri "$base/pagos" -Headers $hj `
  -Body (@{ clienteId=$cli.id; tipoOrigen='alquiler_vehiculo'; referenciaId=[guid]::NewGuid().Guid; tipoPago='saldo'; metodoPago='efectivo'; monto=500 } | ConvertTo-Json)
$anulado = Invoke-RestMethod -Method Post -Uri "$base/pagos/$($pago2.id)/anular" -Headers $hj -Body (@{ motivo='Error de caja E2E' } | ConvertTo-Json)
Add-Result "Anular pago -> reembolsado" ($anulado.estado -eq 'reembolsado') "estado=$($anulado.estado)"

# 6) Listar pagos del cliente
$lista = Invoke-RestMethod -Uri "$base/pagos?clienteId=$($cli.id)&size=50" -Headers $h
Add-Result "Listar pagos del cliente" ($lista.totalElements -ge 2) "total=$($lista.totalElements)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
