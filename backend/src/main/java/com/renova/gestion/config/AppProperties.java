package com.renova.gestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Bootstrap bootstrap = new Bootstrap();
    private boolean seedDemoData = true;

    public Jwt getJwt() {
        return jwt;
    }

    public Cors getCors() {
        return cors;
    }

    public Bootstrap getBootstrap() {
        return bootstrap;
    }

    public boolean isSeedDemoData() {
        return seedDemoData;
    }

    public void setSeedDemoData(boolean seedDemoData) {
        this.seedDemoData = seedDemoData;
    }

    public static class Jwt {
        private String secret;
        private long ttlMinutes = 720;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getTtlMinutes() {
            return ttlMinutes;
        }

        public void setTtlMinutes(long ttlMinutes) {
            this.ttlMinutes = ttlMinutes;
        }
    }

    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:5173");

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Bootstrap {
        private String adminEmail = "admin@renova-btp.com";
        private String adminPassword = "RenovaAdmin2026!";
        private String adminNom = "Direction RENOVA";
        private String employeEmail = "employe@renova-btp.com";
        private String employePassword = "RenovaEmploye2026!";
        private String employeNom = "Agent showroom";

        public String getAdminEmail() {
            return adminEmail;
        }

        public void setAdminEmail(String adminEmail) {
            this.adminEmail = adminEmail;
        }

        public String getAdminPassword() {
            return adminPassword;
        }

        public void setAdminPassword(String adminPassword) {
            this.adminPassword = adminPassword;
        }

        public String getAdminNom() {
            return adminNom;
        }

        public void setAdminNom(String adminNom) {
            this.adminNom = adminNom;
        }

        public String getEmployeEmail() {
            return employeEmail;
        }

        public void setEmployeEmail(String employeEmail) {
            this.employeEmail = employeEmail;
        }

        public String getEmployePassword() {
            return employePassword;
        }

        public void setEmployePassword(String employePassword) {
            this.employePassword = employePassword;
        }

        public String getEmployeNom() {
            return employeNom;
        }

        public void setEmployeNom(String employeNom) {
            this.employeNom = employeNom;
        }
    }
}
