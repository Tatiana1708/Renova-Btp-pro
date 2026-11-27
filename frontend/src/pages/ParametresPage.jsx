import { useEffect, useState } from "react";
import { api } from "../api/client.js";
import { Alert, Card, Field, Loading, PageHeader } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

const VIDE = {
  nomSociete: "",
  slogan: "",
  specialites: "",
  whatsapp: "",
  appel: "",
  logoData: "",
  adresse: "",
  ville: "",
  pays: "",
  telephone: "",
  email: "",
  numeroContribuable: "",
  devise: "FCFA",
  tauxTva: 0,
  mentionsLegales: "",
  conditionsPaiement: "",
  autoriserStockNegatif: false,
};

export default function ParametresPage() {
  const { estAdmin } = useAuth();
  const [formulaire, setFormulaire] = useState(VIDE);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [message, setMessage] = useState("");
  const [envoi, setEnvoi] = useState(false);

  useEffect(() => {
    api("/parametres")
      .then((parametres) => setFormulaire({ ...VIDE, ...parametres }))
      .catch((e) => setErreur(e.message))
      .finally(() => setChargement(false));
  }, []);

  const changer = (champ) => (event) => {
    const valeur = event.target.type === "checkbox" ? event.target.checked : event.target.value;
    setFormulaire((actuel) => ({ ...actuel, [champ]: valeur }));
  };

  const chargerLogo = (event) => {
    const fichier = event.target.files?.[0];
    if (!fichier) return;
    if (fichier.size > 500000) {
      setErreur("Le logo doit peser moins de 500 Ko.");
      return;
    }
    const lecteur = new FileReader();
    lecteur.onload = () => setFormulaire((actuel) => ({ ...actuel, logoData: String(lecteur.result) }));
    lecteur.readAsDataURL(fichier);
  };

  const enregistrer = async (event) => {
    event.preventDefault();
    setEnvoi(true);
    setErreur("");
    try {
      const enregistre = await api("/parametres", {
        method: "PUT",
        body: { ...formulaire, tauxTva: Number(formulaire.tauxTva || 0) },
      });
      setFormulaire({ ...VIDE, ...enregistre });
      setMessage("Parametres enregistres.");
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnvoi(false);
    }
  };

  if (chargement) {
    return <Loading label="Chargement des parametres…" />;
  }

  return (
    <>
      <PageHeader
        titre="Parametres"
        sousTitre="Identite de l'entreprise, devise, TVA et regles de gestion."
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>
      <Alert tone="ok" onClose={() => setMessage("")}>
        {message}
      </Alert>
      {!estAdmin && (
        <Alert tone="info">Consultation seule : seul un administrateur peut modifier ces parametres.</Alert>
      )}

      <form onSubmit={enregistrer}>
        <Card titre="Identite de l'entreprise">
          <div className="grid-2">
            <Field label="Raison sociale" required>
              <input value={formulaire.nomSociete} onChange={changer("nomSociete")} disabled={!estAdmin} required />
            </Field>
            <Field label="Numero contribuable (NIU)">
              <input
                value={formulaire.numeroContribuable || ""}
                onChange={changer("numeroContribuable")}
                disabled={!estAdmin}
              />
            </Field>
            <Field label="Slogan" hint="Affiche sous le nom dans l'en-tete des documents.">
              <input
                value={formulaire.slogan || ""}
                onChange={changer("slogan")}
                disabled={!estAdmin}
                maxLength={200}
              />
            </Field>
            <Field label="Activites / specialites" hint="Separez les activites par un point median.">
              <input
                value={formulaire.specialites || ""}
                onChange={changer("specialites")}
                disabled={!estAdmin}
                maxLength={255}
              />
            </Field>
            <Field label="WhatsApp">
              <input
                value={formulaire.whatsapp || ""}
                onChange={changer("whatsapp")}
                disabled={!estAdmin}
                maxLength={40}
              />
            </Field>
            <Field label="Numero d'appel">
              <input
                value={formulaire.appel || ""}
                onChange={changer("appel")}
                disabled={!estAdmin}
                maxLength={40}
              />
            </Field>
            <Field label="Adresse">
              <input value={formulaire.adresse || ""} onChange={changer("adresse")} disabled={!estAdmin} />
            </Field>
            <Field label="Ville">
              <input value={formulaire.ville || ""} onChange={changer("ville")} disabled={!estAdmin} />
            </Field>
            <Field label="Pays">
              <input value={formulaire.pays || ""} onChange={changer("pays")} disabled={!estAdmin} />
            </Field>
            <Field label="Telephone">
              <input value={formulaire.telephone || ""} onChange={changer("telephone")} disabled={!estAdmin} />
            </Field>
            <Field label="Email">
              <input type="email" value={formulaire.email || ""} onChange={changer("email")} disabled={!estAdmin} />
            </Field>
            <Field label="Devise" required hint="Exemple : FCFA, EUR, USD">
              <input value={formulaire.devise} onChange={changer("devise")} disabled={!estAdmin} required />
            </Field>
          </div>
          <Field label="Logo des documents" hint="PNG ou JPEG, 500 Ko maximum. Affiche en tete des devis, factures et bons de commande.">
            <div>
              {formulaire.logoData && (
                <div style={{ marginBottom: 8 }}>
                  <img src={formulaire.logoData} alt="Logo de l'entreprise" style={{ maxHeight: 64, maxWidth: 220 }} />
                </div>
              )}
              {estAdmin && (
                <div style={{ display: "flex", gap: 8, alignItems: "center" }}>
                  <input type="file" accept="image/png, image/jpeg" onChange={chargerLogo} />
                  {formulaire.logoData && (
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm"
                      onClick={() => setFormulaire((actuel) => ({ ...actuel, logoData: "" }))}
                    >
                      Retirer le logo
                    </button>
                  )}
                </div>
              )}
            </div>
          </Field>
        </Card>

        <Card titre="Facturation et stock">
          <div className="grid-2">
            <Field label="Taux de TVA par defaut (%)" hint="Taux applique par defaut aux nouveaux documents.">
              <input
                type="number"
                min="0"
                max="100"
                step="0.01"
                value={formulaire.tauxTva}
                onChange={changer("tauxTva")}
                disabled={!estAdmin}
              />
            </Field>
            <Field label="Stock negatif">
              <label className="case">
                <input
                  type="checkbox"
                  checked={Boolean(formulaire.autoriserStockNegatif)}
                  onChange={changer("autoriserStockNegatif")}
                  disabled={!estAdmin}
                />
                Autoriser la facturation sous le stock disponible
              </label>
            </Field>
          </div>
          <Field label="Conditions de paiement par defaut">
            <textarea
              rows={2}
              value={formulaire.conditionsPaiement || ""}
              onChange={changer("conditionsPaiement")}
              disabled={!estAdmin}
            />
          </Field>
          <Field label="Mentions legales des documents">
            <textarea
              rows={3}
              value={formulaire.mentionsLegales || ""}
              onChange={changer("mentionsLegales")}
              disabled={!estAdmin}
            />
          </Field>

          <div className="encart">
            <h3>Precaution comptable et fiscale</h3>
            <p>
              Les taux, mentions et calculs doivent etre valides par le responsable comptable de RENOVA
              avant toute utilisation comme document officiel. L'application ne remplace pas une
              comptabilite SYSCOHADA ni un moteur de paie conforme.
            </p>
          </div>

          {estAdmin && (
            <div className="form-actions">
              <button type="submit" className="btn btn-primary" disabled={envoi}>
                {envoi ? "Enregistrement…" : "Enregistrer les parametres"}
              </button>
            </div>
          )}
        </Card>
      </form>
    </>
  );
}
