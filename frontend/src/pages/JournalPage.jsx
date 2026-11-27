import { useCallback, useEffect, useState } from "react";
import { api, query } from "../api/client.js";
import { Alert, Card, Empty, Loading, PageHeader, Pagination } from "../components/ui.jsx";
import { dateHeure } from "../utils/format.js";

export default function JournalPage() {
  const [donnees, setDonnees] = useState({ contenu: [], totalPages: 0, total: 0 });
  const [recherche, setRecherche] = useState("");
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");

  const charger = useCallback(async () => {
    setChargement(true);
    try {
      setErreur("");
      setDonnees(await api(`/audit${query({ recherche, page, taille: 25 })}`));
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [recherche, page]);

  useEffect(() => {
    charger();
  }, [charger]);

  return (
    <>
      <PageHeader
        titre="Journal d'audit"
        sousTitre="Traçabilite des creations, modifications, emmissions et annulations."
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>

      <Card>
        <div className="toolbar">
          <input
            type="search"
            placeholder="Rechercher une action, un utilisateur, un detail…"
            value={recherche}
            onChange={(e) => {
              setRecherche(e.target.value);
              setPage(0);
            }}
          />
          <span className="toolbar-info">{donnees.total} entree(s)</span>
        </div>

        {chargement ? (
          <Loading />
        ) : donnees.contenu.length === 0 ? (
          <Empty titre="Aucune entree pour ces criteres." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Utilisateur</th>
                  <th>Action</th>
                  <th>Objet</th>
                  <th>Details</th>
                </tr>
              </thead>
              <tbody>
                {donnees.contenu.map((entree) => (
                  <tr key={entree.id}>
                    <td className="nowrap">{dateHeure(entree.date)}</td>
                    <td>{entree.utilisateurEmail || "—"}</td>
                    <td>
                      <span className="etiquette-action">{entree.action}</span>
                    </td>
                    <td>
                      {entree.entite || "—"}
                      {entree.entiteId && <small className="sous-texte">#{entree.entiteId}</small>}
                    </td>
                    <td>{entree.details || "—"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        <Pagination page={donnees.page || 0} totalPages={donnees.totalPages} onChange={setPage} />
      </Card>
    </>
  );
}
