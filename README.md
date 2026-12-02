# RENOVA GESTION PRO

Application de gestion de RENOVA CONSULTING BTP S.A.U. — **phase 1 (socle commercial)** du cahier des
charges : comptes et roles, clients/fournisseurs, catalogue et stock, documents commerciaux (devis,
factures, recus, bons de commande) avec PDF, tresorerie, tableau de bord et journal d'audit.

## Pile technique

| Partie | Technologies |
| --- | --- |
| Backend | Java 21 (LTS), Spring Boot 3.4, Spring Web (REST), Spring Data JPA, Bean Validation, Spring Security + JWT, PostgreSQL, Flyway, OpenPDF |
| Frontend | React 18, Vite, React Router, CSS responsive (PWA installable) |

## Demarrage

### 1. Base de donnees (PostgreSQL, port 5433)

```bash
docker compose up -d postgres
```

Une instance PostgreSQL existante peut aussi etre utilisee via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
Le schema est cree par Flyway au premier demarrage.

### 2. Backend (port 8081)

```bash
cd backend
mvn spring-boot:run
```

| Variable | Defaut | Role |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://127.0.0.1:5433/renova_gestion` | Connexion PostgreSQL |
| `SERVER_PORT` | `8081` | Port de l'API |
| `JWT_SECRET` | secret de developpement | Signature des jetons (32 caracteres min.) |
| `JWT_TTL_MINUTES` | `720` | Duree de session |
| `CORS_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Origines autorisees |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@renova-btp.com` / `RenovaAdmin2026!` | Compte administrateur initial |
| `EMPLOYE_EMAIL` / `EMPLOYE_PASSWORD` | `employe@renova-btp.com` / `RenovaEmploye2026!` | Compte employe initial |
| `SEED_DEMO_DATA` | `true` | Jeu de demonstration (tiers, articles, stock, documents, caisse) |

### 3. Frontend (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Ouvrir <http://127.0.0.1:5173> : le site public est servi sur `/`, l'espace de gestion sur
`/tableau-de-bord` (connexion sur `/login`). Le proxy Vite relaie `/api` vers `http://127.0.0.1:8081`
(modifiable avec `API_URL`).

## Modules livres

- **Connexion et roles** : comptes nominatifs, `ADMIN` / `EMPLOYE`, refus des comptes desactives, jetons JWT.
- **Tiers** : clients et fournisseurs, codes automatiques, contacts, activation/desactivation, export CSV.
- **Catalogue et stock** : articles, seuils d'alerte, entrees/sorties/ajustements, stock calcule a partir des
  mouvements, blocage des sorties insuffisantes (parametrable).
- **Documents commerciaux** : brouillon puis emission, numerotation annuelle unique (`DEV-2026-000001`),
  TVA et remises, conversion devis -> facture avec lien conserve, PDF, annulation tracee, sortie de stock
  automatique a l'emission de la facture.
- **Encaissements** : paiement partiel ou total d'une facture, generation d'un recu et d'un mouvement de
  recette, mise a jour du statut.
- **Tresorerie** : comptes caisse/banque, recettes et depenses, soldes recalcules, filtres, export.
- **Pilotage** : chiffre d'affaires du mois et de l'annee, encours clients, solde de tresorerie, alertes
  de stock, evolution sur six mois, derniers documents.
- **Administration** : parametres entreprise (devise, TVA, mentions), utilisateurs, journal d'audit.

## Regles metier cles

- Un document ne recoit son numero qu'a l'emission ; les brouillons peuvent etre modifies ou supprimes.
- Une facture emise sort le stock une seule fois ; l'annulation reintegre les quantites.
- Une facture partiellement payee ne peut pas etre annulee : les corrections de tresorerie restent tracees.
- Les montants sont calcules en `BigDecimal` (arrondi commercial a deux decimales).
- Aucun calcul n'est presente comme une comptabilite SYSCOHADA ni comme une paie conforme : les taux et
  mentions doivent etre valides par le responsable comptable de RENOVA.

## Verifications

```bash
cd backend && mvn -q -DskipTests package
cd frontend && npm run build
```

## API (extrait)

| Prefixe | Contenu |
| --- | --- |
| `/api/auth` | Connexion, session courante |
| `/api/parties` | Clients et fournisseurs |
| `/api/articles` | Articles, alertes, mouvements de stock |
| `/api/documents` | Devis, factures, recus, bons de commande, PDF, paiements, annulation |
| `/api/tresorerie` | Comptes, mouvements, resume |
| `/api/tableau-de-bord` | Indicateurs et listes de pilotage |
| `/api/parametres` | Parametres entreprise (ecriture reservee a `ADMIN`) |
| `/api/users`, `/api/audit` | Administration (reserve a `ADMIN`) |
| `/api/exports/{clients\|fournisseurs\|articles\|documents\|tresorerie}` | Exports CSV |
