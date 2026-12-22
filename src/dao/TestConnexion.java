package dao;

import java.sql.Connection;

public class TestConnexion {
    public static void main(String[] args) {
        try (Connection cn = ConnexionBD.getConnexion()) {
            System.out.println("Connexion réussie");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}