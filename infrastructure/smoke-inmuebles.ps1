# ============================================================
#  smoke-inmuebles.ps1 — E2E del Módulo 06 (Inmuebles)
#  Recorre el catálogo: crear inmueble, imagen, característica,
#  mantenimiento (abre/cierra estado) y cambio de estado, a través
#  de Traefik (:80) con token real de Keycloak.
#  Uso:  pwsh infrastructure/smoke-inmuebles.ps1   (stack levantada)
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

# 1) Tipos seed (6)
$tipos = Invoke-RestMethod -Uri "$base/inmuebles/tipos" -Headers $h
Add-Result "Tipos seed (6)" ($tipos.Count -eq 6) "$($tipos.Count) tipos"
$tipoId = $tipos[0].id

# 2) Crear inmueble (estado=disponible)
$body = @{ tipoId=$tipoId; nombre='[DEMO] Casa Las Palmas'; direccion='Av. Las Palmas 456'; ciudad='Santa Cruz';
           habitaciones=4; banos=3; parqueos=2; precioMes=3200.00; depositoGarantia=3200.00; mesesDeposito=2 } | ConvertTo-Json
$inm = Invoke-RestMethod -Method Post -Uri "$base/inmuebles" -Headers $hj -Body $body
Add-Result "Crear inmueble (201, disponible)" ($inm.estado -eq 'disponible' -and [decimal]$inm.precioMes -gt 0) `
  "estado=$($inm.estado) precioMes=$($inm.precioMes)"
$id = $inm.id

# 3) Imagen
Invoke-RestMethod -Method Post -Uri "$base/inmuebles/$id/imagenes" -Headers $hj `
  -Body (@{ url='http://minio/casa.jpg'; orden=1 } | ConvertTo-Json) | Out-Null
$imgs = Invoke-RestMethod -Uri "$base/inmuebles/$id/imagenes" -Headers $h
Add-Result "Imagen agregada" ($imgs.Count -ge 1) "$($imgs.Count) imagen(es)"

# 4) Característica (texto libre)
Invoke-RestMethod -Method Post -Uri "$base/inmuebles/$id/caracteristicas" -Headers $hj `
  -Body (@{ caracteristica='Piscina' } | ConvertTo-Json) | Out-Null
$caracs = Invoke-RestMethod -Uri "$base/inmuebles/$id/caracteristicas" -Headers $h
Add-Result "Característica agregada" ($caracs.Count -ge 1) "$(( $caracs | ForEach-Object { $_.caracteristica }) -join ', ')"

# 5) Mantenimiento abre estado (-> en_mantenimiento) y registrado_por vía ms-auth
Invoke-RestMethod -Method Post -Uri "$base/inmuebles/$id/mantenimientos" -Headers $hj `
  -Body (@{ descripcion='Pintura general'; fechaSolicitud='2026-06-17' } | ConvertTo-Json) | Out-Null
$trasMant = Invoke-RestMethod -Uri "$base/inmuebles/$id" -Headers $h
Add-Result "Mantenimiento abre -> en_mantenimiento" ($trasMant.estado -eq 'en_mantenimiento') "estado=$($trasMant.estado)"

# 6) Cerrar mantenimiento (-> disponible)
$mantId = (Invoke-RestMethod -Uri "$base/inmuebles/$id/mantenimientos" -Headers $h)[0].id
Invoke-RestMethod -Method Patch -Uri "$base/inmuebles/mantenimientos/$mantId/cerrar" -Headers $hj `
  -Body (@{ fechaEjecucion='2026-06-19'; costo=900.0 } | ConvertTo-Json) | Out-Null
$trasCierre = Invoke-RestMethod -Uri "$base/inmuebles/$id" -Headers $h
Add-Result "Mantenimiento cierra -> disponible" ($trasCierre.estado -eq 'disponible') "estado=$($trasCierre.estado)"

# 7) Cambio de estado (arrendado, lo usará M07) y vuelta a disponible
$arr = Invoke-RestMethod -Method Patch -Uri "$base/inmuebles/$id/estado" -Headers $hj -Body (@{ estado='arrendado' } | ConvertTo-Json)
Invoke-RestMethod -Method Patch -Uri "$base/inmuebles/$id/estado" -Headers $hj -Body (@{ estado='disponible' } | ConvertTo-Json) | Out-Null
Add-Result "PATCH /estado (arrendado)" ($arr.estado -eq 'arrendado') "estado=$($arr.estado)"

# 8) Listado con filtro
$lista = Invoke-RestMethod -Uri "$base/inmuebles?estado=disponible&size=50" -Headers $h
Add-Result "Listado filtrado" ($lista.totalElements -ge 1) "totalElements=$($lista.totalElements)"

# 9) Baja del dato [DEMO]
Invoke-RestMethod -Method Delete -Uri "$base/inmuebles/$id" -Headers $h | Out-Null
$trasBaja = Invoke-RestMethod -Uri "$base/inmuebles/$id" -Headers $h
Add-Result "Baja lógica del [DEMO]" ($trasBaja.estado -eq 'baja') "estado=$($trasBaja.estado)"

# ── Resumen ──────────────────────────────────────────────────
$results | Format-Table -AutoSize
$passed = ($results | Where-Object { $_.OK -eq "PASS" }).Count
$total  = $results.Count
Write-Output ""
Write-Output "RESULTADO: $passed/$total checks E2E en verde."
if ($passed -ne $total) { exit 1 } else { exit 0 }
