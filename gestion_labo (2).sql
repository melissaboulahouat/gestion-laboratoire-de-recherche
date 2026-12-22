-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1:3306
-- Généré le : sam. 12 déc. 2026 à 09:43
-- Version du serveur : 8.4.7
-- Version de PHP : 8.3.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `gestion_labo`
--

-- --------------------------------------------------------

--
CREATE DATABASE IF NOT EXISTS gestion_labo;
USE gestion_labo;

--
-- Structure de la table `etat_avancement`
--

DROP TABLE IF EXISTS `etat_avancement`;
CREATE TABLE IF NOT EXISTS `etat_avancement` (
  `id_etat` int NOT NULL AUTO_INCREMENT,
  `libelle` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id_etat`),
  UNIQUE KEY `libelle` (`libelle`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `etat_avancement`
--

INSERT INTO `etat_avancement` (`id_etat`, `libelle`) VALUES
(1, 'En cours'),
(2, 'Terminé'),
(3, 'Suspendu');

-- --------------------------------------------------------

--
-- Structure de la table `projet`
--

DROP TABLE IF EXISTS `projet`;
CREATE TABLE IF NOT EXISTS `projet` (
  `id_projet` int NOT NULL AUTO_INCREMENT,
  `titre` varchar(150) COLLATE utf8mb4_general_ci NOT NULL,
  `description` text COLLATE utf8mb4_general_ci,
  `date_debut` date NOT NULL,
  `duree_mois` int NOT NULL,
  `date_fin` date DEFAULT NULL,
  `encadreur` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `chercheur` varchar(100) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'Non renseigné',
  `type` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `domaine_theorique` varchar(150) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `methode_analyse` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `materiel_utilise` varchar(150) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `laboratoire_salle` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `id_etat` int NOT NULL,
  `priorite` varchar(10) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'Normale',
  `avancement` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_projet`),
  KEY `fk_projet_etat` (`id_etat`)
) ;

--
-- Déchargement des données de la table `projet`
--

INSERT INTO `projet` (`id_projet`, `titre`, `description`, `date_debut`, `duree_mois`, `date_fin`, `encadreur`, `chercheur`, `type`, `domaine_theorique`, `methode_analyse`, `materiel_utilise`, `laboratoire_salle`, `id_etat`, `priorite`, `avancement`) VALUES
(10, 'LOGIQUE', 'recherche d un etudiant', '2026-08-27', 12, NULL, 'Encadreur A', 'Chercheur A', 'Théorique', 'INFORMATIQUE', 'methode recursive', NULL, NULL, 1, 'Normale', 43);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
