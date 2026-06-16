package com.rental.auth.service;

import java.util.Set;

/** Claims relevantes extraídos del JWT para resolver/aprovisionar el usuario. */
public record IdentidadJwt(
        String sub,
        String email,
        String givenName,
        String familyName,
        Set<String> realmRoles) {
}
