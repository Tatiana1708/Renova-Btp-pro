import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client.js";
import { Alert, Badge, Card, Empty, Loading, PageHeader, Stat } from "../components/ui.jsx";
import { TONS_STATUT, dateCourte, montant, quantite } from "../utils/format.js";

export default function Dashboard() {
  const [donnees, setDonnees] = useState(null);
  const [erreur, setErreur] = useState("");
  const [chargement, setChargement] = useState(true);

  const charger = useCallback(async () => {
    try {
      setErreur("");
      setDonnees(await api("/tableau-de-bord"));
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, []);

  useEffect(() => {
    charger();
  }, [charger]);

  if (chargement) {
    return <Loading label="Preparation du tableau de bord…" />;
  }

  const indicateurs = donnees?.indicateurs || {};
  const ventes = donnees?.ventesParMois || [];
  const maximum = Math.max(...ventes.map((point) => Number(point.montant)), 1);

  return (
    <>
      <PageHeader
        titre="Tableau de bord"
        sousTitre="Vue d'ensemble des ventes, du stock et de la tresorerie du mois."
        actions={
          <>
            <Link className="btn btn-ghost" to="/devis">
              Nouveau devis
            </Link>
            <Link className="btn btn-primary" to="/factures">
              Voir les factures
            </Link>
          </>
        }
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>

      <div className="stats-grid">
        <Stat label="Chiffre d'affaires du mois" valeur={montant(indicateurs.chiffreAffairesMois)} />
        <Stat label="Encours clients" valeur={montant(indicateurs.encoursClients)} note="Factures non soldees" />
        <Stat label="Solde de tresorerie" valeur={montant(indicateurs.soldeTresorerie)} note="Caisse et banque" />
        <Stat
          label="Articles en alerte"
          valeur={indicateurs.articlesEnAlerte ?? 0}
          note="Seuil de stock atteint"
          tone={indicateurs.articlesEnAlerte > 0 ? "stat-alerte" : ""}
        />
      </div>

      <div className="deux-colonnes">
        <Card titre="Chiffre d'affaires des six derniers mois">
          {ventes.length === 0 ? (
            <Empty titre="Aucune facture emise pour le moment." />
          ) : (
            <div className="graphique" role="img" aria-label="Evolution mensuelle du chiffre d'affaires">
              {ventes.map((point) => (
                <div className="graphique-colonne" key={point.mois}>
                  <div className="graphique-valeur">{montant(point.montant, "")}</div>
                  <div className="graphique-barre">
                    <span
                      style={{ height: `${Math.max((Number(point.montant) / maximum) * 100, 2)}%` }}
                      title={`${point.libelle} : ${montant(point.montant)}`}
                    />
                  </div>
                  <div className="graphique-label">{point.libelle}</div>
                </div>
              ))}
            </div>
          )}
          <div className="mini-stats">
            <div>
              <span>Recettes du mois</span>
              <strong>{montant(indicateurs.recettesMois)}</strong>
            </div>
            <div>
              <span>Depenses du mois</span>
              <strong>{montant(indicateurs.depensesMois)}</strong>
            </div>
            <div>
              <span>Devis en attente</span>
              <strong>{indicateurs.devisEnAttente ?? 0}</strong>
            </div>
          </div>
        </Card>

        <Card
          titre="Alertes de stock"
          actions={
            <Link className="lien" to="/articles">
              Gerer le stock
            </Link>
          }
        >
          {(donnees?.alertes || []).length === 0 ? (
            <Empty titre="Aucun article sous son seuil." description="Les niveaux de stock sont corrects." />
          ) : (
            <ul className="liste-alertes">
              {donnees.alertes.map((article) => (
                <li key={article.id}>
                  <div>
                    <strong>{article.designation}</strong>
                    <small>{article.reference}</small>
                  </div>
                  <Badge tone="warn">
                    {quantite(article.quantiteStock)} {article.unite} / seuil {quantite(article.seuilStock)}
                  </Badge>
                </li>
              ))}
            </ul>
          )}
        </Card>
      </div>

      <div className="deux-colonnes">
        <Card titre="Derniers documents">
          {(donnees?.documentsRecents || []).length === 0 ? (
            <Empty titre="Aucun document cree.">
              <Link className="btn btn-primary btn-sm" to="/documents/nouveau?type=DEVIS">
                Creer un devis
              </Link>
            </Empty>
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Document</th>
                    <th>Tiers</th>
                    <th>Date</th>
                    <th className="droite">Montant</th>
                    <th>Statut</th>
                  </tr>
                </thead>
                <tbody>
                  {donnees.documentsRecents.map((doc) => (
                    <tr key={doc.id}>
                      <td>
                        <Link className="lien-fort" to={`/documents/${doc.id}`}>
                          {doc.numero || `${doc.typeLibelle} (brouillon)`}
                        </Link>
                        <small className="sous-texte">{doc.typeLibelle}</small>
                      </td>
                      <td>{doc.partyNom || "—"}</td>
                      <td>{dateCourte(doc.dateDocument)}</td>
                      <td className="droite">{montant(doc.totalTtc)}</td>
                      <td>
                        <Badge tone={TONS_STATUT[doc.statut]}>{doc.statutLibelle}</Badge>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>

        <Card
          titre="Comptes de tresorerie"
          actions={
            <Link className="lien" to="/tresorerie">
              Voir les mouvements
            </Link>
          }
        >
          <ul className="liste-comptes">
            {(donnees?.comptes || []).map((compte) => (
              <li key={compte.id}>
                <div>
                  <strong>{compte.nom}</strong>
                  <small>{compte.typeLibelle}</small>
                </div>
                <span className={`solde ${Number(compte.solde) < 0 ? "negatif" : ""}`}>
                  {montant(compte.solde)}
                </span>
              </li>
            ))}
          </ul>
        </Card>
      </div>
    </>
  );
}
