# Gestion d'un laboratoire de recherche

Projet universitaire que j'ai réalisé seule en L3 informatique.
L'application permet de gérer les projets de recherche d'un laboratoire.

## Ce qu'on peut faire
- Ajouter, modifier et supprimer un projet de recherche
- Choisir son type : théorique (domaine, méthode d'analyse)
  ou expérimental (matériel utilisé, salle du laboratoire)
- Indiquer le chercheur et l'encadreur
- Suivre son état : En cours, Terminé ou Suspendu
- Choisir une priorité : Basse, Normale ou Haute
- Suivre l'avancement en pourcentage
- Voir l'échéance et le rythme de chaque projet
- Être averti quand une échéance est proche
- À 100 % d'avancement, le projet passe à « Terminé »
  et la date de fin devient celle du jour

## Technologies
Java, Swing, JDBC, MySQL, NetBeans

## Organisation du code
Le projet est séparé en trois parties : présentation, service et DAO.

## Comment le lancer
1. Importer le fichier `gestion_labo.sql` dans MySQL.
2. Ouvrir le projet avec NetBeans.
3. Ajouter le connecteur MySQL (JDBC) aux bibliothèques, si besoin.
4. Vérifier les paramètres de connexion, puis exécuter.
