import { useCallback, useEffect, useState } from "react";
import { api, downloadFile, query } from "../api/client.js";
import {
  Alert,
  Badge,
  Card,
  Empty,
  Field,
  Loading,
  Modal,
  PageHeader,
  Pagination,
  Stat,
} from "../components/ui.jsx";
import { dateCourte, montant, aujourdHui } from "../utils/format.js";
import { useAuth } from "../context/AuthContext.jsx";

const MOUVEMENT_VIDE = {
  compteId: "",
  type: "RECETTE",
  montant: "",
  date: aujourdHui(),
  categorie: "",
  motif: "",
  pieceReference: "",
};

export default function TresoreriePage() {
  const { estAdmin } = useAuth();
  const [resume, setResume] = useState(null);
  const [mouvements, setMouvements] = useState({ contenu: [], totalPages: 0, total: 0 });
  const [filtres, setFiltres] = useState({ compteId: "", type: "", du: "", au: "" });
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [message, setMessage] = useState("");
  const [modaleCompte, setModaleCompte] = useState(false);
  const [compteForm, setCompteForm] = useState({ nom: "", type: "CAISSE", soldeInitial: "0", actif: true });
  const [mouvementForm, setMouvementForm] = useState(MOUVEMENT_VIDE);
  const [envoi, setEnvoi] = useState(false);

  const chargerResume = useCallback(async () => {
    try {
      setResume(await api("/tresorerie/resume"));
    } catch (e) {
      setErreur(e.message);
    }
  }, []);

  const chargerMouvements = useCallback(async () => {
    setChargement(true);
    try {
      setErreur("");
      setMouvements(
        await api(
          `/tresorerie/mouvements${query({ ...filtres, page, taille: 20 })}`
        )
      );
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [filtres, page]);

  useEffect(() => {
    chargerResume();
  }, [chargerResume]);

  useEffect(() => {
    chargerMouvements();
  }, [chargerMouvements]);

  useEffect(() => {
    if (resume && !mouvementForm.compteId && resume.comptes.length > 0) {
      const premier = resume.comptes.find((compte) => compte.actif) || resume.comptes[0];
      setMouvementForm((actuel) => ({ ...actuel, compteId: String(premier.id) }));
    }
  }, [resume, mouvementForm.compteId]);

  const rafraichir = async () => {
    await Promise.all([chargerResume(), chargerMouvements()]);
  };

  const enregistrerMouvement = async (event) => {
    event.preventDefault();
    setEnvoi(true);
    setErreur("");
    try {
      await api("/tresorerie/mouvements", {
        method: "POST",
        body: {
          compteId: Number(mouvementForm.compteId),
          type: mouvementForm.type,
          montant: Number(mouvementForm.montant),
          date: mouvementForm.date || null,
          categorie: mouvementForm.categorie,
          motif: mouvementForm.motif || null,
          pieceReference: mouvementForm.pieceReference || null,
        },
      });
      setMessage("Mouvement enregistre et solde recalcule.");
      setMouvementForm((actuel) => ({
        ...MOUVEMENT_VIDE,
        compteId: actuel.compteId,
        type: actuel.type,
      }));
      await rafraichir();
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnvoi(false);
    }
  };

  const creerCompte = async (event) => {
    event.preventDefault();
    setEnvoi(true);
    setErreur("");
    try {
      await api("/tresorerie/comptes", {
        method: "POST",
        body: { ...compteForm, soldeInitial: Number(compteForm.soldeInitial || 0) },
      });
      setMessage("Compte de tresorerie cree.");
      setModaleCompte(false);
      setCompteForm({ nom: "", type: "CAISSE", soldeInitial: "0", actif: true });
      await rafraichir();
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnvoi(false);
    }
  };

  const supprimerMouvement = async (mouvement) => {
    if (!window.confirm("Supprimer ce mouvement de tresorerie ?")) return;
    try {
      await api(`/tresorerie/mouvements/${mouvement.id}`, { method: "DELETE" });
      setMessage("Mouvement supprime.");
      await rafraichir();
    } catch (e) {
      setErreur(e.message);
    }
  };

  return (
    <>
      <PageHeader
        titre="Tresorerie"
        sousTitre="Comptes de caisse et de banque, recettes, depenses et soldes."
        actions={
          <>
            <button
              type="button"
              className="btn btn-ghost"
              onClick={() => downloadFile("/exports/tresorerie", "tresorerie.csv")}
            >
              Exporter
            </button>
            {estAdmin && (
              <button type="button" className="btn btn-ghost" onClick={() => setModaleCompte(true)}>
                Nouveau compte
              </button>
            )}
          </>
        }
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>
      <Alert tone="ok" onClose={() => setMessage("")}>
        {message}
      </Alert>

      <div className="stats-grid">
        <Stat label="Solde total" valeur={montant(resume?.soldeTotal)} note="Comptes actifs" />
        <Stat label="Recettes du mois" valeur={montant(resume?.recettesMois)} />
        <Stat label="Depenses du mois" valeur={montant(resume?.depensesMois)} />
        <Stat label="Mouvements" valeur={mouvements.total} note="Selon les filtres" />
      </div>

      <div className="grille-comptes">
        {(resume?.comptes || []).map((compte) => (
          <div className="carte-compte" key={compte.id}>
            <div className="carte-compte-head">
              <span className="puche">{compte.type === "CAISSE" ? "Caisse" : "Banque"}</span>
              <Badge tone={compte.actif ? "ok" : "neutral"}>{compte.actif ? "Actif" : "Inactif"}</Badge>
            </div>
            <h3>{compte.nom}</h3>
            <p className={`solde ${Number(compte.solde) < 0 ? "negatif" : ""}`}>{montant(compte.solde)}</p>
            <small className="muted">Solde initial : {montant(compte.soldeInitial)}</small>
          </div>
        ))}
      </div>

      <div className="deux-colonnes">
        <Card titre="Nouveau mouvement">
          <form onSubmit={enregistrerMouvement} className="formulaire">
            <div className="switch-type">
              <button
                type="button"
                className={`switch-btn ${mouvementForm.type === "RECETTE" ? "actif recette" : ""}`}
                onClick={() => setMouvementForm({ ...mouvementForm, type: "RECETTE" })}
              >
                Recette
              </button>
              <button
                type="button"
                className={`switch-btn ${mouvementForm.type === "DEPENSE" ? "actif depense" : ""}`}
                onClick={() => setMouvementForm({ ...mouvementForm, type: "DEPENSE" })}
              >
                Depense
              </button>
            </div>
            <div className="grid-2">
              <Field label="Compte" required>
                <select
                  value={mouvementForm.compteId}
                  onChange={(e) => setMouvementForm({ ...mouvementForm, compteId: e.target.value })}
                  required
                >
                  <option value="">— Selectionner —</option>
                  {(resume?.comptes || [])
                    .filter((compte) => compte.actif)
                    .map((compte) => (
                      <option key={compte.id} value={compte.id}>
                        {compte.nom}
                      </option>
                    ))}
                </select>
              </Field>
              <Field label="Montant" required>
                <input
                  type="number"
                  min="0.01"
                  step="0.01"
                  value={mouvementForm.montant}
                  onChange={(e) => setMouvementForm({ ...mouvementForm, montant: e.target.value })}
                  required
                />
              </Field>
              <Field label="Date" required>
                <input
                  type="date"
                  value={mouvementForm.date}
                  onChange={(e) => setMouvementForm({ ...mouvementForm, date: e.target.value })}
                  required
                />
              </Field>
              <Field label="Categorie" required hint="Vente, loyer, transport, salaire…">
                <input
                  value={mouvementForm.categorie}
                  onChange={(e) => setMouvementForm({ ...mouvementForm, categorie: e.target.value })}
                  required
                  maxLength={80}
                />
              </Field>
            </div>
            <Field label="Motif">
              <input
                value={mouvementForm.motif}
                onChange={(e) => setMouvementForm({ ...mouvementForm, motif: e.target.value })}
                maxLength={255}
              />
            </Field>
            <Field label="Piece justificative">
              <input
                value={mouvementForm.pieceReference}
                onChange={(e) => setMouvementForm({ ...mouvementForm, pieceReference: e.target.value })}
                maxLength={80}
              />
            </Field>
            <button type="submit" className="btn btn-primary btn-bloc" disabled={envoi}>
              {envoi ? "Enregistrement…" : "Enregistrer le mouvement"}
            </button>
          </form>
        </Card>

        <Card titre="Historique des mouvements">
          <div className="toolbar toolbar-wrap">
            <select
              value={filtres.compteId}
              onChange={(e) => {
                setFiltres({ ...filtres, compteId: e.target.value });
                setPage(0);
              }}
            >
              <option value="">Tous les comptes</option>
              {(resume?.comptes || []).map((compte) => (
                <option key={compte.id} value={compte.id}>
                  {compte.nom}
                </option>
              ))}
            </select>
            <select
              value={filtres.type}
              onChange={(e) => {
                setFiltres({ ...filtres, type: e.target.value });
                setPage(0);
              }}
            >
              <option value="">Recettes et depenses</option>
              <option value="RECETTE">Recettes</option>
              <option value="DEPENSE">Depenses</option>
            </select>
            <input
              type="date"
              value={filtres.du}
              onChange={(e) => {
                setFiltres({ ...filtres, du: e.target.value });
                setPage(0);
              }}
            />
            <input
              type="date"
              value={filtres.au}
              onChange={(e) => {
                setFiltres({ ...filtres, au: e.target.value });
                setPage(0);
              }}
            />
          </div>

          {chargement ? (
            <Loading />
          ) : mouvements.contenu.length === 0 ? (
            <Empty titre="Aucun mouvement." description="Enregistrez une recette ou une depense." />
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Compte</th>
                    <th>Categorie</th>
                    <th className="droite">Montant</th>
                    <th className="droite">Piece</th>
                    {estAdmin && <th />}
                  </tr>
                </thead>
                <tbody>
                  {mouvements.contenu.map((mouvement) => (
                    <tr key={mouvement.id}>
                      <td>{dateCourte(mouvement.date)}</td>
                      <td>{mouvement.compteNom}</td>
                      <td>
                        {mouvement.categorie}
                        {mouvement.documentNumero && (
                          <small className="sous-texte">{mouvement.documentNumero}</small>
                        )}
                      </td>
                      <td className={`droite ${mouvement.type === "DEPENSE" ? "texte-depense" : "texte-recette"}`}>
                        {mouvement.type === "DEPENSE" ? "−" : "+"} {montant(mouvement.montant)}
                      </td>
                      <td className="droite">{mouvement.pieceReference || "—"}</td>
                      {estAdmin && (
                        <td className="droite">
                          {!mouvement.documentNumero && (
                            <button
                              type="button"
                              className="btn btn-ghost btn-sm"
                              onClick={() => supprimerMouvement(mouvement)}
                            >
                              Supprimer
                            </button>
                          )}
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <Pagination page={mouvements.page || 0} totalPages={mouvements.totalPages} onChange={setPage} />
        </Card>
      </div>

      {modaleCompte && (
        <Modal titre="Nouveau compte de tresorerie" onClose={() => setModaleCompte(false)}>
          <form onSubmit={creerCompte} className="formulaire">
            <Field label="Nom du compte" required>
              <input
                value={compteForm.nom}
                onChange={(e) => setCompteForm({ ...compteForm, nom: e.target.value })}
                required
                maxLength={100}
              />
            </Field>
            <div className="grid-2">
              <Field label="Type" required>
                <select
                  value={compteForm.type}
                  onChange={(e) => setCompteForm({ ...compteForm, type: e.target.value })}
                >
                  <option value="CAISSE">Caisse</option>
                  <option value="BANQUE">Banque</option>
                </select>
              </Field>
              <Field label="Solde initial" required>
                <input
                  type="number"
                  step="0.01"
                  value={compteForm.soldeInitial}
                  onChange={(e) => setCompteForm({ ...compteForm, soldeInitial: e.target.value })}
                  required
                />
              </Field>
            </div>
            <label className="case">
              <input
                type="checkbox"
                checked={compteForm.actif}
                onChange={(e) => setCompteForm({ ...compteForm, actif: e.target.checked })}
              />
              Compte actif
            </label>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModaleCompte(false)}>
                Annuler
              </button>
              <button type="submit" className="btn btn-primary" disabled={envoi}>
                Creer le compte
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
