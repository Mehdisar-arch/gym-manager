package com.gym.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class StatistiquesJdbcDAO {

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public StatistiquesJdbcDAO(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    public long compterMembresActifs() {
        String sql = "SELECT COUNT(*) FROM membres WHERE archive = false";
        try (Connection cn = DriverManager.getConnection(jdbcUrl, username, password);
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors du comptage des membres actifs", e);
        }
    }

    public BigDecimal sommeRevenusMois(int annee, int mois) {
        LocalDate debut = LocalDate.of(annee, mois, 1);
        LocalDate fin = debut.withDayOfMonth(debut.lengthOfMonth());
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM paiements WHERE date BETWEEN ? AND ?";
        try (Connection cn = DriverManager.getConnection(jdbcUrl, username, password);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors du calcul des revenus mensuels", e);
        }
    }
}