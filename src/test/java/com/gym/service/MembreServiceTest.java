package com.gym.service;

import com.gym.exception.AuthentificationException;
import com.gym.exception.ValidationException;
import com.gym.model.Membre;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MembreServiceTest {

    @Test
    void creerMembre_sansNom_lanceValidationException() {
        MembreService service = new MembreService(new AuthService());
        Membre membre = new Membre();
        membre.setPrenom("Yassine");
        membre.setTelephone("0600000000");

        assertThrows(ValidationException.class, () -> service.creerMembre(membre));
    }

    @Test
    void archiverMembre_sansConnexion_lanceAuthentificationException() {
        MembreService service = new MembreService(new AuthService());
        assertThrows(AuthentificationException.class, () -> service.archiverMembre(1L));
    }
}