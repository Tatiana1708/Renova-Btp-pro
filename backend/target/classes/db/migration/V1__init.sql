-- RENOVA GESTION PRO - schema initial (phase 1)

CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    nom             VARCHAR(150) NOT NULL,
    email           VARCHAR(180) NOT NULL,
    mot_de_passe    VARCHAR(255) NOT NULL,
    role            VARCHAR(20)  NOT NULL,
    actif           BOOLEAN      NOT NULL DEFAULT TRUE,
    derniere_connexion TIMESTAMPTZ,
    cree_le         TIMESTAMPTZ  NOT NULL,
    modifie_le      TIMESTAMPTZ
);
CREATE UNIQUE INDEX ux_users_email ON users (LOWER(email));

CREATE TABLE parties (
    id                  BIGSERIAL PRIMARY KEY,
    code                VARCHAR(40)  NOT NULL,
    type                VARCHAR(20)  NOT NULL,
    nom                 VARCHAR(180) NOT NULL,
    personne_contact    VARCHAR(150),
    email               VARCHAR(180),
    telephone           VARCHAR(40),
    adresse             VARCHAR(255),
    ville               VARCHAR(100),
    pays                VARCHAR(100),
    numero_contribuable VARCHAR(60),
    notes               VARCHAR(1000),
    actif               BOOLEAN      NOT NULL DEFAULT TRUE,
    cree_le             TIMESTAMPTZ  NOT NULL,
    modifie_le          TIMESTAMPTZ
);
CREATE UNIQUE INDEX ux_parties_code ON parties (code);
CREATE INDEX ix_parties_type ON parties (type);

CREATE TABLE articles (
    id             BIGSERIAL PRIMARY KEY,
    reference      VARCHAR(60)  NOT NULL,
    designation    VARCHAR(200) NOT NULL,
    unite          VARCHAR(30)  NOT NULL DEFAULT 'U',
    categorie      VARCHAR(80),
    prix_unitaire  NUMERIC(14,2) NOT NULL DEFAULT 0,
    prix_achat     NUMERIC(14,2),
    seuil_stock    NUMERIC(14,3) NOT NULL DEFAULT 0,
    actif          BOOLEAN       NOT NULL DEFAULT TRUE,
    cree_le        TIMESTAMPTZ   NOT NULL,
    modifie_le     TIMESTAMPTZ
);
CREATE UNIQUE INDEX ux_articles_reference ON articles (reference);

CREATE TABLE stock_movements (
    id                 BIGSERIAL PRIMARY KEY,
    article_id         BIGINT       NOT NULL REFERENCES articles (id),
    type               VARCHAR(20)  NOT NULL,
    quantite           NUMERIC(14,3) NOT NULL,
    motif              VARCHAR(255),
    date_mouvement     DATE         NOT NULL,
    document_numero    VARCHAR(40),
    utilisateur_email  VARCHAR(180),
    cree_le            TIMESTAMPTZ  NOT NULL
);
CREATE INDEX ix_stock_movements_article ON stock_movements (article_id);
CREATE INDEX ix_stock_movements_document ON stock_movements (document_numero);

CREATE TABLE document_sequences (
    id        BIGSERIAL PRIMARY KEY,
    type      VARCHAR(20) NOT NULL,
    annee     INT         NOT NULL,
    compteur  BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT ux_document_sequences UNIQUE (type, annee)
);

CREATE TABLE commercial_documents (
    id                 BIGSERIAL PRIMARY KEY,
    type               VARCHAR(20)  NOT NULL,
    numero             VARCHAR(40),
    statut             VARCHAR(30)  NOT NULL,
    party_id           BIGINT       REFERENCES parties (id),
    date_document      DATE         NOT NULL,
    date_echeance      DATE,
    taux_tva           NUMERIC(5,2) NOT NULL DEFAULT 0,
    remise_globale     NUMERIC(5,2) NOT NULL DEFAULT 0,
    total_ht           NUMERIC(16,2) NOT NULL DEFAULT 0,
    total_tva          NUMERIC(16,2) NOT NULL DEFAULT 0,
    total_ttc          NUMERIC(16,2) NOT NULL DEFAULT 0,
    notes              VARCHAR(2000),
    conditions         VARCHAR(1000),
    motif_annulation   VARCHAR(500),
    parent_id          BIGINT       REFERENCES commercial_documents (id),
    cree_par           VARCHAR(180),
    emis_le            TIMESTAMPTZ,
    cree_le            TIMESTAMPTZ  NOT NULL,
    modifie_le         TIMESTAMPTZ
);
CREATE UNIQUE INDEX ux_documents_numero ON commercial_documents (numero);
CREATE INDEX ix_documents_type ON commercial_documents (type);
CREATE INDEX ix_documents_party ON commercial_documents (party_id);

CREATE TABLE document_lines (
    id             BIGSERIAL PRIMARY KEY,
    document_id    BIGINT       NOT NULL REFERENCES commercial_documents (id) ON DELETE CASCADE,
    article_id     BIGINT       REFERENCES articles (id),
    designation    VARCHAR(200) NOT NULL,
    quantite       NUMERIC(14,3) NOT NULL,
    prix_unitaire  NUMERIC(14,2) NOT NULL,
    remise         NUMERIC(5,2)  NOT NULL DEFAULT 0,
    total_ligne    NUMERIC(16,2) NOT NULL,
    position       INT           NOT NULL DEFAULT 0
);
CREATE INDEX ix_document_lines_document ON document_lines (document_id);

CREATE TABLE cash_accounts (
    id            BIGSERIAL PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    type          VARCHAR(20)  NOT NULL,
    solde_initial NUMERIC(16,2) NOT NULL DEFAULT 0,
    actif         BOOLEAN       NOT NULL DEFAULT TRUE,
    cree_le       TIMESTAMPTZ   NOT NULL,
    modifie_le    TIMESTAMPTZ
);

CREATE TABLE cash_movements (
    id                 BIGSERIAL PRIMARY KEY,
    account_id         BIGINT       NOT NULL REFERENCES cash_accounts (id),
    type               VARCHAR(20)  NOT NULL,
    montant            NUMERIC(16,2) NOT NULL,
    date_mouvement     DATE         NOT NULL,
    categorie          VARCHAR(80),
    motif              VARCHAR(255),
    document_id        BIGINT       REFERENCES commercial_documents (id),
    piece_reference    VARCHAR(80),
    utilisateur_email  VARCHAR(180),
    cree_le            TIMESTAMPTZ  NOT NULL
);
CREATE INDEX ix_cash_movements_account ON cash_movements (account_id);
CREATE INDEX ix_cash_movements_date ON cash_movements (date_mouvement);

CREATE TABLE company_settings (
    id                  BIGINT PRIMARY KEY,
    nom_societe         VARCHAR(180) NOT NULL,
    adresse             VARCHAR(255),
    ville               VARCHAR(100),
    pays                VARCHAR(100),
    telephone           VARCHAR(60),
    email               VARCHAR(180),
    numero_contribuable VARCHAR(60),
    devise              VARCHAR(10)  NOT NULL DEFAULT 'FCFA',
    taux_tva            NUMERIC(5,2) NOT NULL DEFAULT 0,
    mentions_legales    VARCHAR(1500),
    conditions_paiement VARCHAR(500),
    autoriser_stock_negatif BOOLEAN NOT NULL DEFAULT FALSE,
    modifie_le          TIMESTAMPTZ
);

CREATE TABLE audit_logs (
    id                 BIGSERIAL PRIMARY KEY,
    action             VARCHAR(80)  NOT NULL,
    entite             VARCHAR(60),
    entite_id          VARCHAR(60),
    details            VARCHAR(1000),
    utilisateur_email  VARCHAR(180),
    cree_le            TIMESTAMPTZ  NOT NULL
);
CREATE INDEX ix_audit_logs_date ON audit_logs (cree_le);
