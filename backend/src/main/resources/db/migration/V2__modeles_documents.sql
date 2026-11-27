-- Champs d'identite utilises dans l'en-tete des modeles de documents.
ALTER TABLE company_settings ADD COLUMN slogan      VARCHAR(200);
ALTER TABLE company_settings ADD COLUMN specialites VARCHAR(255);
ALTER TABLE company_settings ADD COLUMN whatsapp    VARCHAR(40);
ALTER TABLE company_settings ADD COLUMN appel       VARCHAR(40);
ALTER TABLE company_settings ADD COLUMN logo_data   TEXT;

-- Champs propres aux modeles Devis / Facture / Bon de commande.
ALTER TABLE commercial_documents ADD COLUMN objet                VARCHAR(300);
ALTER TABLE commercial_documents ADD COLUMN reference_externe    VARCHAR(120);
ALTER TABLE commercial_documents ADD COLUMN validite_jours       INT;
ALTER TABLE commercial_documents ADD COLUMN delai_estimation     VARCHAR(120);
ALTER TABLE commercial_documents ADD COLUMN modalites_paiement   VARCHAR(255);
ALTER TABLE commercial_documents ADD COLUMN mode_paiement        VARCHAR(120);
ALTER TABLE commercial_documents ADD COLUMN reference_paiement   VARCHAR(120);
ALTER TABLE commercial_documents ADD COLUMN lieu_livraison       VARCHAR(255);
ALTER TABLE commercial_documents ADD COLUMN date_souhaitee       DATE;
ALTER TABLE commercial_documents ADD COLUMN conditions_livraison VARCHAR(500);

-- Colonne "Unite" du tableau des lignes.
ALTER TABLE document_lines ADD COLUMN unite VARCHAR(30);

-- Valeurs par defaut de l'en-tete, sans ecraser une saisie existante.
UPDATE company_settings SET
    slogan = COALESCE(NULLIF(slogan, ''), 'Vision, expertise et innovation dans le BTP au Cameroun'),
    specialites = COALESCE(NULLIF(specialites, ''),
        'Peinture • Étanchéité • Résine époxy • Décoration • Travaux BTP'),
    whatsapp = COALESCE(NULLIF(whatsapp, ''), '697 184 016'),
    appel = COALESCE(NULLIF(appel, ''), '659 928 501'),
    email = CASE WHEN email IS NULL OR email = 'contact@renova-btp.com'
                 THEN 'renovaplus237consulting@gmail.com' ELSE email END,
    nom_societe = CASE WHEN nom_societe = 'RENOVA CONSULTING BTP S.A.U.'
                       THEN 'RENOVA CONSULTING BTP' ELSE nom_societe END
WHERE id = 1;

UPDATE document_lines l SET unite = a.unite
FROM articles a
WHERE l.article_id = a.id AND l.unite IS NULL;
