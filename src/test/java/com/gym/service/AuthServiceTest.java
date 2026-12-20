package com.gym.service;

import com.gym.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    @Test
    void connecter_avecChampsVides_lanceValidationException() {
        AuthService service = new AuthService();
        assertThrows(ValidationException.class, () -> service.connecter("", "1234"));
    }
}