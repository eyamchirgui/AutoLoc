-- Jeu de données de test pour l'Atelier 9 (MySQL - base autoloc_db)
-- Exécuter une fois que Spring Boot a créé les tables (spring.jpa.hibernate.ddl-auto=update)

USE autoloc_db;

-- 1. Agences
INSERT INTO agence (nom, ville, adresse, telephone) VALUES ('AutoLoc Tunis', 'Tunis', 'Avenue Habib Bourguiba', '71000001');
SET @ag_tunis = LAST_INSERT_ID();

INSERT INTO agence (nom, ville, adresse, telephone) VALUES ('AutoLoc Sfax', 'Sfax', 'Route de Gabès', '74000002');
SET @ag_sfax = LAST_INSERT_ID();

-- 2. Véhicules
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id)
VALUES ('AT9-100-TU', 'Hyundai', 'Tucson', 'SUV', 180.00, 'DISPONIBLE', @ag_tunis);
SET @v_suv_libre = LAST_INSERT_ID();

INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id)
VALUES ('AT9-200-TU', 'Kia', 'Sportage', 'SUV', 190.00, 'DISPONIBLE', @ag_tunis);
SET @v_suv_reserve = LAST_INSERT_ID();

INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id)
VALUES ('AT9-300-TU', 'Nissan', 'Qashqai', 'SUV', 170.00, 'MAINTENANCE', @ag_tunis);

INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id)
VALUES ('AT9-400-TU', 'Renault', 'Clio', 'CITADINE', 95.00, 'DISPONIBLE', @ag_sfax);
SET @v_citadine_sfax = LAST_INSERT_ID();

-- 3. Clients (6 clients pour vérifier le Top 5)
INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Ben Ali', 'Sami', 'at9.sami@autoloc.tn', '22000001', 'AT9-PERM-001', CURDATE());
SET @c1 = LAST_INSERT_ID();

INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Trabelsi', 'Amira', 'at9.amira@autoloc.tn', '22000002', 'AT9-PERM-002', CURDATE());
SET @c2 = LAST_INSERT_ID();

INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Gharbi', 'Youssef', 'at9.youssef@autoloc.tn', '22000003', 'AT9-PERM-003', CURDATE());
SET @c3 = LAST_INSERT_ID();

INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Mansouri', 'Nour', 'at9.nour@autoloc.tn', '22000004', 'AT9-PERM-004', CURDATE());
SET @c4 = LAST_INSERT_ID();

INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Jaziri', 'Karim', 'at9.karim@autoloc.tn', '22000005', 'AT9-PERM-005', CURDATE());
SET @c5 = LAST_INSERT_ID();

INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Khelifi', 'Ines', 'at9.ines@autoloc.tn', '22000006', 'AT9-PERM-006', CURDATE());
SET @c6 = LAST_INSERT_ID();

-- 4. Réservations & Contrats
-- Contrat arrivant à échéance sous 48h (date_fin = CURDATE() + 1 jour) et montant > 400
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES (CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'CONFIRMEE', @v_suv_reserve, @c1);
SET @r1 = LAST_INSERT_ID();

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES (CURDATE(), 550.00, 1, @r1);

-- Autres réservations pour Sami Ben Ali sur v_suv_libre (pour tester tri dateFin décroissant)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES (DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'CONFIRMEE', @v_suv_libre, @c1);
SET @r2 = LAST_INSERT_ID();

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES (CURDATE(), 300.00, 1, @r2);

INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES (DATE_ADD(CURDATE(), INTERVAL 4 DAY), DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'CONFIRMEE', @v_suv_libre, @c1);
SET @r3 = LAST_INSERT_ID();

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES (CURDATE(), 250.00, 1, @r3);

-- Réservations pour le classement Top 5 (c5=5, c2=4, c1=3, c3=2, c4=1, c6=1 avec contrat Sfax)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id) VALUES
(DATE_ADD(CURDATE(), INTERVAL 20 DAY), DATE_ADD(CURDATE(), INTERVAL 21 DAY), 'CONFIRMEE', @v_citadine_sfax, @c2),
(DATE_ADD(CURDATE(), INTERVAL 22 DAY), DATE_ADD(CURDATE(), INTERVAL 23 DAY), 'CONFIRMEE', @v_citadine_sfax, @c2),
(DATE_ADD(CURDATE(), INTERVAL 24 DAY), DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'CONFIRMEE', @v_citadine_sfax, @c2),
(DATE_ADD(CURDATE(), INTERVAL 26 DAY), DATE_ADD(CURDATE(), INTERVAL 27 DAY), 'ANNULEE', @v_suv_libre, @c2),
(DATE_ADD(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 31 DAY), 'CONFIRMEE', @v_citadine_sfax, @c3),
(DATE_ADD(CURDATE(), INTERVAL 32 DAY), DATE_ADD(CURDATE(), INTERVAL 33 DAY), 'CONFIRMEE', @v_citadine_sfax, @c3),
(DATE_ADD(CURDATE(), INTERVAL 50 DAY), DATE_ADD(CURDATE(), INTERVAL 51 DAY), 'CONFIRMEE', @v_citadine_sfax, @c5),
(DATE_ADD(CURDATE(), INTERVAL 52 DAY), DATE_ADD(CURDATE(), INTERVAL 53 DAY), 'CONFIRMEE', @v_citadine_sfax, @c5),
(DATE_ADD(CURDATE(), INTERVAL 54 DAY), DATE_ADD(CURDATE(), INTERVAL 55 DAY), 'CONFIRMEE', @v_citadine_sfax, @c5),
(DATE_ADD(CURDATE(), INTERVAL 56 DAY), DATE_ADD(CURDATE(), INTERVAL 57 DAY), 'CONFIRMEE', @v_citadine_sfax, @c5),
(DATE_ADD(CURDATE(), INTERVAL 58 DAY), DATE_ADD(CURDATE(), INTERVAL 59 DAY), 'CONFIRMEE', @v_citadine_sfax, @c5);

-- Contrat pour Agence Sfax (200.00) rattaché à @c4 (ainsi @c6 reste à 0 réservation)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES (DATE_ADD(CURDATE(), INTERVAL 65 DAY), DATE_ADD(CURDATE(), INTERVAL 66 DAY), 'CONFIRMEE', @v_citadine_sfax, @c4);
SET @r_sfax = LAST_INSERT_ID();

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES (CURDATE(), 200.00, 1, @r_sfax);

SELECT @c1 AS id_client_sami, @v_suv_libre AS id_vehicule_suv_libre;
