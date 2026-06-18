# ============================================================
#  smoke-dashboard.ps1 — E2E del Módulo 11 (Dashboard)
#  Consulta el resumen agregado de KPIs a través de Traefik (:80)
#  con token real de Keycloak y valida coherencia.
#  Uso:  pwsh infrastructure/smoke-dashboard.ps1   (stack levantada)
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
$h = @{ Authorization = "Bearer $token" }

# 1) Resumen del dashboard (agregado de todos los dominios)
$r = Invoke-RestMethod -Uri "$base/dashboard/resumen" -Headers $h
Add-Result "Resumen 200 con generadoAt" ([bool]$r.generadoAt) "generado=$($r.generadoAt)"

# 2) KPIs presentes y no negativos
$noNeg = ($r.vehiculosTotal -ge 0 -and $r.inmueblesTotal -ge 0 -and $r.clientesTotal -ge 0 -and $r.pagosProcesados -ge 0)
Add-Result "KPIs no negativos" $noNeg "veh=$($r.vehiculosTotal) inm=$($r.inmueblesTotal) cli=$($r.clientesTotal) pagos=$($r.pagosProcesados)"

# 3) Coherencia: disponibles <= total
$coh = ($r.vehiculosDisponibles -le $r.vehiculosTotal -and $r.inmueblesDisponibles -le $r.inmueblesTotal)
Add-Result "Coherencia disponibles <= total" $coh "vehDisp=$($r.vehiculosDisponibles)/$($r.vehiculosTotal) inmDisp=$($r.inmueblesDisponibles)/$($r.inmueblesTotal)"

# 4) Refleja datos reales creados en módulos previos (al menos un dominio con datos)
$conDatos = ($r.vehiculosTotal -gt 0 -or $r.inmueblesTotal -gt 0 -or $r.clientesTotal -gt 0)
Add-Result "Refleja datos reales (algún total > 0)" $conDatos "alq=$($r.alquileresActivos) arr=$($r.arrendamientosActivos)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
