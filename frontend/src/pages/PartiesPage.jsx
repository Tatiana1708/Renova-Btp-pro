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
} from "../components/ui.jsx";

const VIDE = {
  code: "",
  nom: "",
  personneContact: "",
  email: "",
  telephone: "",
  adresse: "",
  ville: "",
  pays: "Cameroun",
  numeroContribuable: "",
  notes: "",
  actif: true,
};

export default function PartiesPage({ type }) {
  const estClient = type === "CLIENT";
  const titre = estClient ? "Clients" : "Fournisseurs";
  const [donnees, setDonnees] = useState({ contenu: [], totalPages: 0, total: 0 });
  const [recherche, setRecherche] = useState("");
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [message, setMessage] = useState("");
  const [modal, setModal] = useState(null);
  const [formulaire, setFormulaire] = useState(VIDE);
  const [enregistrement, setEnregistrement] = useState(false);

  const charger = useCallback(async () => {
    setChargement(true);
    try {
      setErreur("");
      const resultat = await api(
        `/parties${query({ type, recherche, page, taille: 15 })}`
      );
      setDonnees(resultat);
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [type, recherche, page]);

  useEffect(() => {
    charger();
  }, [charger]);

  const ouvrirCreation = () => {
    setFormulaire(VIDE);
    setMessage("");
    setModal({ mode: "creation" });
  };

  const ouvrirEdition = (partie) => {
    setFormulaire({
      code: partie.code || "",
      nom: partie.nom || "",
      personneContact: partie.personneContact || "",
      email: partie.email || "",
      telephone: partie.telephone || "",
      adresse: partie.adresse || "",
      ville: partie.ville || "",
      pays: partie.pays || "Cameroun",
      numeroContribuable: partie.numeroContribuable || "",
      notes: partie.notes || "",
      actif: partie.actif,
    });
    setMessage("");
    setModal({ mode: "edition", id: partie.id });
  };

  const changer = (champ) => (event) => {
    const valeur = event.target.type === "checkbox" ? event.target.checked : event.target.value;
    setFormulaire((actuel) => ({ ...actuel, [champ]: valeur }));
  };

  const enregistrer = async (event) => {
    event.preventDefault();
    setEnregistrement(true);
    setErreur("");
    try {
      const corps = { ...formulaire, type, code: formulaire.code || null };
      if (modal.mode === "creation") {
        await api("/parties", { method: "POST", body: corps });
        setMessage("Tiers cree.");
      } else {
        await api(`/parties/${modal.id}`, { method: "PUT", body: corps });
        setMessage("Tiers mis a jour.");
      }
      setModal(null);
      charger();
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnregistrement(false);
    }
  };

  const basculerStatut = async (partie) => {
    try {
      await api(`/parties/${partie.id}/statut?actif=${!partie.actif}`, { method: "PATCH" });
      charger();
    } catch (e) {
      setErreur(e.message);
    }
  };

  return (
    <>
      <PageHeader
        titre={titre}
        sousTitre={
          estClient
            ? "Fiches clients, contacts et historique de documents."
            : "Fournisseurs et partenaires d'approvisionnement."
        }
        actions={
          <>
            <button
              type="button"
              className="btn btn-ghost"
              onClick={() =>
                downloadFile(`/exports/${estClient ? "clients" : "fournisseurs"}`, `${titre.toLowerCase()}.csv`)
              }
            >
              Exporter
            </button>
            <button type="button" className="btn btn-primary" onClick={ouvrirCreation}>
              {estClient ? "Nouveau client" : "Nouveau fournisseur"}
            </button>
          </>
        }
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>
      <Alert tone="ok" onClose={() => setMessage("")}>
        {message}
      </Alert>

      <Card>
        <div className="toolbar">
          <input
            type="search"
            placeholder="Rechercher par nom, code, telephone, ville…"
            value={recherche}
            onChange={(e) => {
              setRecherche(e.target.value);
              setPage(0);
            }}
          />
          <span className="toolbar-info">{donnees.total} fiche(s)</span>
        </div>

        {chargement ? (
          <Loading />
        ) : donnees.contenu.length === 0 ? (
          <Empty titre="Aucune fiche trouvee." description="Creez un premier tiers pour commencer." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Nom</th>
                  <th>Contact</th>
                  <th>Ville</th>
                  <th className="droite">Documents</th>
                  <th>Statut</th>
                  <th className="droite">Actions</th>
                </tr>
              </thead>
              <tbody>
                {donnees.contenu.map((partie) => (
                  <tr key={partie.id}>
                    <td className="mono">{partie.code}</td>
                    <td>
                      <strong>{partie.nom}</strong>
                      {partie.numeroContribuable && (
                        <small className="sous-texte">NIU {partie.numeroContribuable}</small>
                      )}
                    </td>
                    <td>
                      {partie.personneContact || "—"}
                      <small className="sous-texte">{partie.telephone || partie.email || ""}</small>
                    </td>
                    <td>{partie.ville || "—"}</td>
                    <td className="droite">{partie.nombreDocuments}</td>
                    <td>
                      <Badge tone={partie.actif ? "ok" : "neutral"}>
                        {partie.actif ? "Actif" : "Inactif"}
                      </Badge>
                    </td>
                    <td className="droite actions-cellule">
                      <button type="button" className="btn btn-ghost btn-sm" onClick={() => ouvrirEdition(partie)}>
                        Modifier
                      </button>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => basculerStatut(partie)}
                      >
                        {partie.actif ? "Desactiver" : "Reactiver"}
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

      {modal && (
        <Modal
          titre={modal.mode === "creation" ? `Nouveau ${estClient ? "client" : "fournisseur"}` : "Modifier le tiers"}
          onClose={() => setModal(null)}
          taille="lg"
        >
          <form onSubmit={enregistrer} className="formulaire">
            <div className="grid-2">
              <Field label="Nom / raison sociale" required>
                <input value={formulaire.nom} onChange={changer("nom")} required maxLength={180} />
              </Field>
              <Field label="Code" hint="Laissez vide pour une numerotation automatique.">
                <input value={formulaire.code} onChange={changer("code")} maxLength={40} />
              </Field>
              <Field label="Personne de contact">
                <input value={formulaire.personneContact} onChange={changer("personneContact")} />
              </Field>
              <Field label="Telephone">
                <input value={formulaire.telephone} onChange={changer("telephone")} />
              </Field>
              <Field label="Email">
                <input type="email" value={formulaire.email} onChange={changer("email")} />
              </Field>
              <Field label="Numero contribuable">
                <input value={formulaire.numeroContribuable} onChange={changer("numeroContribuable")} />
              </Field>
              <Field label="Adresse">
                <input value={formulaire.adresse} onChange={changer("adresse")} />
              </Field>
              <Field label="Ville">
                <input value={formulaire.ville} onChange={changer("ville")} />
              </Field>
              <Field label="Pays">
                <input value={formulaire.pays} onChange={changer("pays")} />
              </Field>
              <Field label="Statut">
                <label className="case">
                  <input type="checkbox" checked={formulaire.actif} onChange={changer("actif")} />
                  Fiche active
                </label>
              </Field>
            </div>
            <Field label="Notes internes">
              <textarea rows={3} value={formulaire.notes} onChange={changer("notes")} />
            </Field>

            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModal(null)}>
                Annuler
              </button>
              <button type="submit" className="btn btn-primary" disabled={enregistrement}>
                {enregistrement ? "Enregistrement…" : "Enregistrer"}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
