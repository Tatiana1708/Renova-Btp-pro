import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, query } from "../api/client.js";
import PdfPreview from "../components/PdfPreview.jsx";
import {
  Alert,
  Badge,
  Card,
  Empty,
  Loading,
  PageHeader,
  Pagination,
} from "../components/ui.jsx";
import { TONS_STATUT, TYPES_DOCUMENT, dateCourte, montant } from "../utils/format.js";

const STATUTS = [
  ["", "Tous les statuts"],
  ["BROUILLON", "Brouillon"],
  ["EMIS", "Emis"],
  ["ACCEPTE", "Accepte"],
  ["PARTIELLEMENT_PAYE", "Partiellement paye"],
  ["PAYE", "Paye"],
  ["ANNULE", "Annule"],
];

export default function DocumentsPage({ type }) {
  const information = TYPES_DOCUMENT[type];
  const [donnees, setDonnees] = useState({ contenu: [], totalPages: 0, total: 0 });
  const [recherche, setRecherche] = useState("");
  const [statut, setStatut] = useState("");
  const [du, setDu] = useState("");
  const [au, setAu] = useState("");
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [apercu, setApercu] = useState(null);

  const charger = useCallback(async () => {
    setChargement(true);
    try {
      setErreur("");
      setDonnees(
        await api(
          `/documents${query({ type, statut, recherche, du, au, page, taille: 15 })}`
        )
      );
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [type, statut, recherche, du, au, page]);

  useEffect(() => {
    charger();
  }, [charger]);

  const peutCreer = type !== "RECU";

  return (
    <>
      <PageHeader
        titre={information.libellePluriel}
        sousTitre={
          type === "RECU"
            ? "Recus generes automatiquement lors des encaissements."
            : `Documents ${information.libellePluriel.toLowerCase()}, statuts et exports PDF.`
        }
        actions={
          peutCreer && (
            <Link className="btn btn-primary" to={`/documents/nouveau?type=${type}`}>
              {type === "FACTURE" ? "Nouvelle facture" : type === "BON_COMMANDE" ? "Nouveau bon" : "Nouveau devis"}
            </Link>
          )
        }
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>

      <Card>
        <div className="toolbar toolbar-wrap">
          <input
            type="search"
            placeholder="Numero ou nom du tiers…"
            value={recherche}
            onChange={(e) => {
              setRecherche(e.target.value);
              setPage(0);
            }}
          />
          <select
            value={statut}
            onChange={(e) => {
              setStatut(e.target.value);
              setPage(0);
            }}
          >
            {STATUTS.map(([valeur, label]) => (
              <option key={valeur} value={valeur}>
                {label}
              </option>
            ))}
          </select>
          <label className="date-filtre">
            Du
            <input
              type="date"
              value={du}
              onChange={(e) => {
                setDu(e.target.value);
                setPage(0);
              }}
            />
          </label>
          <label className="date-filtre">
            Au
            <input
              type="date"
              value={au}
              onChange={(e) => {
                setAu(e.target.value);
                setPage(0);
              }}
            />
          </label>
          <span className="toolbar-info">{donnees.total} document(s)</span>
        </div>

        {chargement ? (
          <Loading />
        ) : donnees.contenu.length === 0 ? (
          <Empty
            titre="Aucun document pour ces criteres."
            description={peutCreer ? "Creez un document ou elargissez les filtres." : undefined}
          />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Numero</th>
                  <th>Tiers</th>
                  <th>Date</th>
                  <th className="droite">Total TTC</th>
                  {type !== "DEVIS" && type !== "BON_COMMANDE" && <th className="droite">Reste</th>}
                  <th>Statut</th>
                  <th className="droite">Actions</th>
                </tr>
              </thead>
              <tbody>
                {donnees.contenu.map((doc) => (
                  <tr key={doc.id}>
                    <td>
                      <Link className="lien-fort" to={`/documents/${doc.id}`}>
                        {doc.numero || "Brouillon"}
                      </Link>
                      <small className="sous-texte">{doc.typeLibelle}</small>
                    </td>
                    <td>{doc.partyNom || "—"}</td>
                    <td>{dateCourte(doc.dateDocument)}</td>
                    <td className="droite">{montant(doc.totalTtc)}</td>
                    {type !== "DEVIS" && type !== "BON_COMMANDE" && (
                      <td className={`droite ${Number(doc.resteAPayer) > 0 ? "texte-alerte" : ""}`}>
                        {montant(doc.resteAPayer)}
                      </td>
                    )}
                    <td>
                      <Badge tone={TONS_STATUT[doc.statut]}>{doc.statutLibelle}</Badge>
                    </td>
                    <td className="droite actions-cellule">
                      <Link className="btn btn-ghost btn-sm" to={`/documents/${doc.id}`}>
                        Ouvrir
                      </Link>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => setApercu(doc)}
                      >
                        Aperçu PDF
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        <Pagination page={donnees.page || 0} totalPages={donnees.totalPages} onChange={setPage} />
      </Card>

      {apercu && (
        <PdfPreview
          chemin={`/documents/${apercu.id}/pdf`}
          titre={`Aperçu ${apercu.numero || "du document"}`}
          nomFichier={`${apercu.numero || "document"}.pdf`}
          onClose={() => setApercu(null)}
        />
      )}
    </>
  );
}
