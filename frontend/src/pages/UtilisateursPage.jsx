import { useCallback, useEffect, useState } from "react";
import { api, query } from "../api/client.js";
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
import { dateHeure } from "../utils/format.js";

const VIDE = { nom: "", email: "", motDePasse: "", role: "EMPLOYE", actif: true };

export default function UtilisateursPage() {
  const [donnees, setDonnees] = useState({ contenu: [], totalPages: 0, total: 0 });
  const [recherche, setRecherche] = useState("");
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [message, setMessage] = useState("");
  const [modal, setModal] = useState(null);
  const [formulaire, setFormulaire] = useState(VIDE);
  const [motDePasse, setMotDePasse] = useState("");
  const [envoi, setEnvoi] = useState(false);

  const charger = useCallback(async () => {
    setChargement(true);
    try {
      setErreur("");
      setDonnees(await api(`/users${query({ recherche, page, taille: 15 })}`));
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [recherche, page]);

  useEffect(() => {
    charger();
  }, [charger]);

  const ouvrirCreation = () => {
    setFormulaire(VIDE);
    setMessage("");
    setModal({ mode: "creation" });
  };

  const ouvrirEdition = (utilisateur) => {
    setFormulaire({
      nom: utilisateur.nom,
      email: utilisateur.email,
      motDePasse: "",
      role: utilisateur.role,
      actif: utilisateur.actif,
    });
    setMessage("");
    setModal({ mode: "edition", id: utilisateur.id });
  };

  const changer = (champ) => (event) => {
    const valeur = event.target.type === "checkbox" ? event.target.checked : event.target.value;
    setFormulaire((actuel) => ({ ...actuel, [champ]: valeur }));
  };

  const enregistrer = async (event) => {
    event.preventDefault();
    setEnvoi(true);
    setErreur("");
    try {
      if (modal.mode === "creation") {
        await api("/users", {
          method: "POST",
          body: {
            nom: formulaire.nom,
            email: formulaire.email,
            motDePasse: formulaire.motDePasse,
            role: formulaire.role,
          },
        });
        setMessage("Compte cree.");
      } else {
        await api(`/users/${modal.id}`, {
          method: "PUT",
          body: {
            nom: formulaire.nom,
            email: formulaire.email,
            role: formulaire.role,
            actif: formulaire.actif,
          },
        });
        setMessage("Compte mis a jour.");
      }
      setModal(null);
      charger();
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnvoi(false);
    }
  };

  const reinitialiser = async (event) => {
    event.preventDefault();
    setEnvoi(true);
    setErreur("");
    try {
      await api(`/users/${modal.id}/mot-de-passe`, {
        method: "POST",
        body: { motDePasse },
      });
      setMessage("Mot de passe reinitialise.");
      setModal(null);
      setMotDePasse("");
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnvoi(false);
    }
  };

  return (
    <>
      <PageHeader
        titre="Utilisateurs"
        sousTitre="Comptes nominatifs, roles et etat d'activation."
        actions={
          <button type="button" className="btn btn-primary" onClick={ouvrirCreation}>
            Nouvel utilisateur
          </button>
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
            placeholder="Rechercher par nom ou email…"
            value={recherche}
            onChange={(e) => {
              setRecherche(e.target.value);
              setPage(0);
            }}
          />
          <span className="toolbar-info">{donnees.total} compte(s)</span>
        </div>

        {chargement ? (
          <Loading />
        ) : donnees.contenu.length === 0 ? (
          <Empty titre="Aucun compte." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Nom</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Statut</th>
                  <th>Derniere connexion</th>
                  <th className="droite">Actions</th>
                </tr>
              </thead>
              <tbody>
                {donnees.contenu.map((utilisateur) => (
                  <tr key={utilisateur.id}>
                    <td>
                      <strong>{utilisateur.nom}</strong>
                    </td>
                    <td>{utilisateur.email}</td>
                    <td>
                      <Badge tone={utilisateur.role === "ADMIN" ? "info" : "neutral"}>
                        {utilisateur.role === "ADMIN" ? "Administrateur" : "Employe"}
                      </Badge>
                    </td>
                    <td>
                      <Badge tone={utilisateur.actif ? "ok" : "danger"}>
                        {utilisateur.actif ? "Actif" : "Desactive"}
                      </Badge>
                    </td>
                    <td>{utilisateur.derniereConnexion ? dateHeure(utilisateur.derniereConnexion) : "—"}</td>
                    <td className="droite actions-cellule">
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => ouvrirEdition(utilisateur)}
                      >
                        Modifier
                      </button>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => {
                          setMotDePasse("");
                          setModal({ mode: "motdepasse", id: utilisateur.id, nom: utilisateur.nom });
                        }}
                      >
                        Mot de passe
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

      {modal && modal.mode !== "motdepasse" && (
        <Modal
          titre={modal.mode === "creation" ? "Nouvel utilisateur" : "Modifier l'utilisateur"}
          onClose={() => setModal(null)}
        >
          <form onSubmit={enregistrer} className="formulaire">
            <Field label="Nom complet" required>
              <input value={formulaire.nom} onChange={changer("nom")} required maxLength={150} />
            </Field>
            <Field label="Adresse email" required>
              <input type="email" value={formulaire.email} onChange={changer("email")} required />
            </Field>
            {modal.mode === "creation" ? (
              <Field label="Mot de passe initial" required hint="8 caracteres minimum.">
                <input
                  type="password"
                  value={formulaire.motDePasse}
                  onChange={changer("motDePasse")}
                  required
                  minLength={8}
                />
              </Field>
            ) : (
              <label className="case">
                <input type="checkbox" checked={formulaire.actif} onChange={changer("actif")} />
                Compte actif
              </label>
            )}
            <Field label="Role" required>
              <select value={formulaire.role} onChange={changer("role")}>
                <option value="EMPLOYE">Employe</option>
                <option value="ADMIN">Administrateur</option>
              </select>
            </Field>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModal(null)}>
                Annuler
              </button>
              <button type="submit" className="btn btn-primary" disabled={envoi}>
                {envoi ? "Enregistrement…" : "Enregistrer"}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {modal?.mode === "motdepasse" && (
        <Modal titre={`Mot de passe — ${modal.nom}`} onClose={() => setModal(null)}>
          <form onSubmit={reinitialiser} className="formulaire">
            <Field label="Nouveau mot de passe" required hint="8 caracteres minimum.">
              <input
                type="password"
                value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)}
                required
                minLength={8}
              />
            </Field>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModal(null)}>
                Annuler
              </button>
              <button type="submit" className="btn btn-primary" disabled={envoi}>
                Reinitialiser
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
