import { TestBed } from '@angular/core/testing';
import { KeycloakService } from './keycloak.service';

describe('KeycloakService', () => {
  let service: KeycloakService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(KeycloakService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('reports no session before init', () => {
    expect(service.authenticated).toBe(false);
    expect(service.token).toBeUndefined();
  });

  it('returns empty roles and false hasRole when unauthenticated', () => {
    expect(service.roles).toEqual([]);
    expect(service.hasRole('admin')).toBe(false);
  });
});
