export const environment = {
  production: false,
  // Las APIs se consumen vía Traefik (un solo origen). Cada ms expone /api/v1/...
  apiBaseUrl: 'http://localhost',
  keycloak: {
    url: 'http://localhost:8080',
    realm: 'alquileres',
    clientId: 'rental-web',
  },
};
