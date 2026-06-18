# ============================================================
#  create-keycloak-client.ps1 — Crea (idempotente) un cliente
#  confidential de servicio en el realm 'alquileres' vía API admin.
#  Necesario para los microservicios añadidos después del import
#  inicial del realm (M09+), sin re-importar (que borraría datos).
#  Uso:  pwsh infrastructure/create-keycloak-client.ps1 -ClientId ms-notificaciones
# ============================================================
param(
  [string]$ClientId = "ms-notificaciones",
  [string]$Secret = "secret",
  [string]$Kc = "http://localhost:8080",
  [string]$Realm = "alquileres",
  [string]$AdminUser = "admin",
  [string]$AdminPass = "admin"
)
$ErrorActionPreference = "Stop"

$tok = (Invoke-RestMethod -Method Post -Uri "$Kc/realms/master/protocol/openid-connect/token" `
  -ContentType 'application/x-www-form-urlencoded' `
  -Body @{ grant_type='password'; client_id='admin-cli'; username=$AdminUser; password=$AdminPass }).access_token
$h = @{ Authorization = "Bearer $tok" }

$existing = Invoke-RestMethod -Uri "$Kc/admin/realms/$Realm/clients?clientId=$ClientId" -Headers $h
if ($existing.Count -gt 0) {
  Write-Output "Cliente '$ClientId' ya existe (id $($existing[0].id)). Nada que hacer."
  exit 0
}

$body = @{
  clientId               = $ClientId
  secret                 = $Secret
  protocol               = 'openid-connect'
  enabled                = $true
  publicClient           = $false
  serviceAccountsEnabled = $true
  standardFlowEnabled    = $false
  directAccessGrantsEnabled = $false
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "$Kc/admin/realms/$Realm/clients" -Headers $h -ContentType 'application/json' -Body $body | Out-Null
Write-Output "Cliente '$ClientId' creado en el realm '$Realm'."
