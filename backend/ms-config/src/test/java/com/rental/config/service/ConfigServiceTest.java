package com.rental.config.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.rental.config.dto.request.ConfiguracionRequest;
import com.rental.config.exception.BusinessException;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ConfigServiceTest {

    @Inject
    ConfigService service;

    @Test
    void getInt_parseaSeed() {
        assertEquals(3, service.getInt("dias_gracia_mora"));
    }

    @Test
    void obtener_inexistente_lanza404() {
        BusinessException ex = assertThrows(BusinessException.class, () -> service.obtener("clave_que_no_existe"));
        assertEquals(404, ex.getStatusCode());
    }

    @Test
    @TestTransaction
    void crear_claveDuplicada_lanza409() {
        ConfiguracionRequest req = ConfiguracionRequest.builder()
                .clave("moneda").valor("USD").build();
        BusinessException ex = assertThrows(BusinessException.class, () -> service.crear(req));
        assertEquals(409, ex.getStatusCode());
    }
}
