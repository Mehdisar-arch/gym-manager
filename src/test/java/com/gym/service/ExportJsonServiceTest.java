package com.gym.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportJsonServiceTest {

    @Test
    void toJson_avecLocalDateEtBigDecimal_produitJsonLisible() {
        ExportJsonService service = new ExportJsonService();
        String json = service.toJson(new StatsService.DashboardStats(
            12L,
            new BigDecimal("4500.00"),
            1,
            3
        ));
        assertTrue(json.contains("\"membresActifs\" : 12"));
        assertTrue(json.contains("4500.00"));
    }
}