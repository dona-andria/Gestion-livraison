-- Comptes de démonstration (un par rôle). À exécuter APRÈS gestion_livraison.sql.
-- Les mots de passe sont en clair ici : l'API les remplace automatiquement par un hachage BCrypt
-- à son prochain démarrage. Démarrez donc l'API après l'import, puis connectez-vous.
USE gestion_livraison;

INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, telephone, actif) VALUES
('Rakoto',  'Dispatch', 'dispatcher@livraison.mg', 'dispatcher123', 'DISPATCHER', '0340000001', 1),
('Rabe',    'Livreur',  'livreur@livraison.mg',    'livreur123',    'LIVREUR',    '0340000002', 1),
('Rasoa',   'Client',   'client@livraison.mg',     'client123',     'CLIENT',     '0340000003', 1);

INSERT INTO livreur (utilisateur_id, statut, nb_livraisons, note_moyenne)
SELECT id, 'DISPONIBLE', 0, 0 FROM utilisateur WHERE email = 'livreur@livraison.mg';
