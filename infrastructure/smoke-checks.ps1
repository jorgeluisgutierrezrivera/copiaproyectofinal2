# ============================================================
#  smoke-checks.ps1 — Verificación de la infraestructura (Módulo 00)
#  Línea base de pruebas: 5/5.
#  Uso:  pwsh infrastructure/smoke-checks.ps1   (con la stack levantada)
# ============================================================
$ErrorActionPreference = "Continue"
$results = @()

function Add-Result($name, $ok, $detail) {
  $script:results += [pscustomobject]@{ Check = $name; OK = ($ok ? "PASS" : "FAIL"); Detalle = $detail }
}

function Test-Http($url, $expected = 200, $retries = 1, $delay = 2) {
  for ($i = 0; $i -lt $retries; $i++) {
    try {
      $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
      if ($r.StatusCode -eq $expected) { return @{ ok = $true; code = $r.StatusCode } }
    } catch {
      $code = $_.Exception.Response.StatusCode.value__
      if ($code -eq $expected) { return @{ ok = $true; code = $code } }
    }
    Start-Sleep -Seconds $delay
  }
  return @{ ok = $false; code = "sin respuesta" }
}

# 1) PostgreSQL: 11 bases db_* creadas
$dbs = docker exec rental-postgres psql -U postgres -tAc "SELECT datname FROM pg_database WHERE datname LIKE 'db_%' ORDER BY 1" 2>&1
$dbList = ($dbs -split "`n" | Where-Object { $_ -match '^db_' })
Add-Result "PostgreSQL: 11 bases db_*" ($dbList.Count -eq 11) "$($dbList.Count)/11: $($dbList -join ', ')"

# 2) Keycloak: realm 'alquileres' accesible (OIDC well-known). Reintenta hasta 30 veces.
$kc = Test-Http "http://localhost:8080/realms/alquileres/.well-known/openid-configuration" 200 30 3
Add-Result "Keycloak: realm alquileres" $kc.ok "HTTP $($kc.code)"

# 3) RabbitMQ Management UI
$rmq = Test-Http "http://localhost:15672" 200 5 2
Add-Result "RabbitMQ: Management UI" $rmq.ok "HTTP $($rmq.code)"

# 4) MinIO: health ready + buckets creados
$minio = Test-Http "http://localhost:9000/minio/health/ready" 200 5 2
$bucketsLog = docker logs rental-minio-init 2>&1 | Out-String
$bucketsOk = $bucketsLog -match "Buckets MinIO listos"
Add-Result "MinIO: health + buckets" ($minio.ok -and $bucketsOk) "health HTTP $($minio.code); buckets: $([bool]$bucketsOk)"

# 5) Traefik: dashboard
$traefik = Test-Http "http://localhost:8888/dashboard/" 200 5 2
Add-Result "Traefik: dashboard" $traefik.ok "HTTP $($traefik.code)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total smoke checks en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
