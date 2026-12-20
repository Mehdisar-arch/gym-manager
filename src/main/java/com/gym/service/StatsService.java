package com.gym.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.gym.dao.StatistiquesJdbcDAO;

public class StatsService {

    public record DashboardStats(
        long membresActifs,
        BigDecimal revenusMoisCourant,
        int abonnementsExpiresMisAJour,
        int abonnementsExpirantSous7Jours
    ) {}

    private final StatistiquesJdbcDAO statsJdbcDAO;
    private final AbonnementService abonnementService;

    public StatsService(StatistiquesJdbcDAO statsJdbcDAO, AbonnementService abonnementService) {
        this.statsJdbcDAO = statsJdbcDAO;
        this.abonnementService = abonnementService;
    }

    public DashboardStats chargerStatistiques(boolean synchroniserExpirations) {
        int expires = synchroniserExpirations ? abonnementService.marquerAbonnementsExpires() : 0;
        long actifs = statsJdbcDAO.compterMembresActifs();
        LocalDate now = LocalDate.now();
        BigDecimal revenus = statsJdbcDAO.sommeRevenusMois(now.getYear(), now.getMonthValue());
        int bientotExpires = abonnementService.listerExpirantSous(7).size();
        return new DashboardStats(actifs, revenus, expires, bientotExpires);
    }
}