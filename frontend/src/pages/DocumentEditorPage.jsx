import { useCallback, useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { api, query } from "../api/client.js";
import { Alert, Card, Empty, Field, Loading, PageHeader } from "../components/ui.jsx";
import { TYPES_DOCUMENT, aujourdHui, montant, quantite } from "../utils/format.js";

let compteur = 0;
const nouvelleLigne = () => ({
  cle: `ligne-${compteur++}`,
  articleId: "",
  designation: "",
  unite: "U",
  quantite: "1",
  prixUnitaire: "",
  remise: "0",
});

export default function DocumentEditorPage() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const typeDepuisUrl = params.get("type") || "DEVIS";

  const [type, setType] = useState(typeDepuisUrl);
  const [tiers, setTiers] = useState([]);
  const [articles, setArticles] = useState([]);
  const [formulaire, setFormulaire] = useState({
    partyId: "",
    dateDocument: aujourdHui(),
    dateEcheance: "",
    tauxTva: "",
    remiseGlobale: "0",
    objet: "",
    referenceExterne: "",
    validiteJours: "",
    delaiEstimation: "",
    modalitesPaiement: "",
    modePaiement: "",
    referencePaiement: "",
    lieuLivraison: "",
    dateSouhaitee: "",
    conditionsLivraison: "",
    notes: "",
    conditions: "",
  });
  const [lignes, setLignes] = useState([nouvelleLigne()]);
  const [chargement, setChargement] = useState(Boolean(id));
  const [enregistrement, setEnregistrement] = useState(false);
  const [erreur, setErreur] = useState("");

  const typeTiers = TYPES_DOCUMENT[type]?.typeTiers || "CLIENT";

  useEffect(() => {
    let actif = true;
    const chargerReferences = async () => {
      try {
        const [listeTiers, listeArticles, parametres] = await Promise.all([
          api(`/parties${query({ type: typeTiers, actif: true, page: 0, taille: 200 })}`),
          api(`/articles${query({ actif: true, page: 0, taille: 200 })}`),
          api("/parametres"),
        ]);
        if (!actif) return;
        setTiers(listeTiers.contenu);
        setArticles(listeArticles.contenu);
        setFormulaire((actuel) =>
          actuel.tauxTva === "" ? { ...actuel, tauxTva: String(parametres.tauxTva ?? 0) } : actuel
        );
      } catch (e) {
        if (actif) setErreur(e.message);
      }
    };
    chargerReferences();
    return () => {
      actif = false;
    };
  }, [typeTiers]);

  useEffect(() => {
    if (!id) return;
    const chargerDocument = async () => {
      try {
        const doc = await api(`/documents/${id}`);
        if (doc.statut !== "BROUILLON") {
          setErreur("Seul un brouillon peut etre modifie.");
          return;
        }
        setType(doc.type);
        setFormulaire({
          partyId: String(doc.partyId || ""),
          dateDocument: doc.dateDocument || aujourdHui(),
          dateEcheance: doc.dateEcheance || "",
          tauxTva: String(doc.tauxTva ?? 0),
          remiseGlobale: String(doc.remiseGlobale ?? 0),
          objet: doc.objet || "",
          referenceExterne: doc.referenceExterne || "",
          validiteJours: doc.validiteJours == null ? "" : String(doc.validiteJours),
          delaiEstimation: doc.delaiEstimation || "",
          modalitesPaiement: doc.modalitesPaiement || "",
          modePaiement: doc.modePaiement || "",
          referencePaiement: doc.referencePaiement || "",
          lieuLivraison: doc.lieuLivraison || "",
          dateSouhaitee: doc.dateSouhaitee || "",
          conditionsLivraison: doc.conditionsLivraison || "",
          notes: doc.notes || "",
          conditions: doc.conditions || "",
        });
        setLignes(
          doc.lignes.length === 0
            ? [nouvelleLigne()]
            : doc.lignes.map((ligne) => ({
                cle: `ligne-${compteur++}`,
                articleId: ligne.articleId ? String(ligne.articleId) : "",
                designation: ligne.designation,
                unite: ligne.unite || "U",
                quantite: String(ligne.quantite),
                prixUnitaire: String(ligne.prixUnitaire),
                remise: String(ligne.remise ?? 0),
              }))
        );
      } catch (e) {
        setErreur(e.message);
      } finally {
        setChargement(false);
      }
    };
    chargerDocument();
  }, [id]);

  const totaux = useMemo(() => {
    const sousTotal = lignes.reduce((somme, ligne) => {
      const brut = Number(ligne.quantite || 0) * Number(ligne.prixUnitaire || 0);
      return somme + brut * (1 - Number(ligne.remise || 0) / 100);
    }, 0);
    const ht = sousTotal * (1 - Number(formulaire.remiseGlobale || 0) / 100);
    const tva = (ht * Number(formulaire.tauxTva || 0)) / 100;
    return { sousTotal, ht, tva, ttc: ht + tva };
  }, [lignes, formulaire.remiseGlobale, formulaire.tauxTva]);

  const changer = (champ) => (event) =>
    setFormulaire((actuel) => ({ ...actuel, [champ]: event.target.value }));

  const changerLigne = (cle, champ, valeur) => {
    setLignes((actuelles) =>
      actuelles.map((ligne) => {
        if (ligne.cle !== cle) return ligne;
        if (champ === "articleId") {
          const article = articles.find((item) => String(item.id) === valeur);
          return {
            ...ligne,
            articleId: valeur,
            designation: article ? article.designation : "",
            unite: article ? article.unite : ligne.unite,
            prixUnitaire: article ? String(article.prixUnitaire) : ligne.prixUnitaire,
          };
        }
        return { ...ligne, [champ]: valeur };
      })
    );
  };

  const ajouterLigne = () => setLignes((actuelles) => [...actuelles, nouvelleLigne()]);
  const supprimerLigne = (cle) =>
    setLignes((actuelles) => (actuelles.length === 1 ? actuelles : actuelles.filter((l) => l.cle !== cle)));

  const enregistrer = async (emettre) => {
    setErreur("");
    if (!formulaire.partyId) {
      setErreur("Selectionnez le tiers du document.");
      return;
    }
    const corps = {
      type,
      partyId: Number(formulaire.partyId),
      dateDocument: formulaire.dateDocument || null,
      dateEcheance: formulaire.dateEcheance || null,
      tauxTva: Number(formulaire.tauxTva || 0),
      remiseGlobale: Number(formulaire.remiseGlobale || 0),
      objet: formulaire.objet || null,
      referenceExterne: formulaire.referenceExterne || null,
      validiteJours: formulaire.validiteJours === "" ? null : Number(formulaire.validiteJours),
      delaiEstimation: formulaire.delaiEstimation || null,
      modalitesPaiement: formulaire.modalitesPaiement || null,
      modePaiement: formulaire.modePaiement || null,
      referencePaiement: formulaire.referencePaiement || null,
      lieuLivraison: formulaire.lieuLivraison || null,
      dateSouhaitee: formulaire.dateSouhaitee || null,
      conditionsLivraison: formulaire.conditionsLivraison || null,
      notes: formulaire.notes || null,
      conditions: formulaire.conditions || null,
      lignes: lignes
        .filter((ligne) => ligne.articleId || ligne.designation)
        .map((ligne) => ({
          articleId: ligne.articleId ? Number(ligne.articleId) : null,
          designation: ligne.designation || null,
          unite: ligne.unite || null,
          quantite: Number(ligne.quantite || 0),
          prixUnitaire: Number(ligne.prixUnitaire || 0),
          remise: Number(ligne.remise || 0),
        })),
    };

    if (corps.lignes.length === 0) {
      setErreur("Ajoutez au moins une ligne au document.");
      return;
    }

    setEnregistrement(true);
    try {
      const enregistre = id
        ? await api(`/documents/${id}`, { method: "PUT", body: corps })
        : await api("/documents", { method: "POST", body: corps });
      if (emettre) {
        await api(`/documents/${enregistre.id}/emettre`, { method: "POST" });
      }
      navigate(`/documents/${enregistre.id}`);
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnregistrement(false);
    }
  };

  if (chargement) {
    return <Loading label="Chargement du document…" />;
  }

  return (
    <>
      <PageHeader
        titre={id ? "Modifier le brouillon" : `Nouveau ${TYPES_DOCUMENT[type]?.libelle.toLowerCase() || "document"}`}
        sousTitre="Renseignez le tiers, les lignes et les conditions, puis enregistrez ou emettez."
        actions={
          <Link className="btn btn-ghost" to={id ? `/documents/${id}` : "/"}>
            Retour
          </Link>
        }
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>

      <Card titre="Informations du document">
        <div className="grid-3">
          <Field label="Type de document" required>
            <select value={type} onChange={(e) => setType(e.target.value)} disabled={Boolean(id)}>
              {Object.entries(TYPES_DOCUMENT)
                .filter(([valeur]) => valeur !== "RECU")
                .map(([valeur, info]) => (
                  <option key={valeur} value={valeur}>
                    {info.libelle}
                  </option>
                ))}
            </select>
          </Field>
          <Field label={typeTiers === "CLIENT" ? "Client" : "Fournisseur"} required>
            <select value={formulaire.partyId} onChange={changer("partyId")} required>
              <option value="">— Selectionner —</option>
              {tiers.map((tiersItem) => (
                <option key={tiersItem.id} value={tiersItem.id}>
                  {tiersItem.nom} ({tiersItem.code})
                </option>
              ))}
            </select>
          </Field>
          <Field label="Date du document" required>
            <input type="date" value={formulaire.dateDocument} onChange={changer("dateDocument")} required />
          </Field>
          <Field label="Date d'echeance">
            <input type="date" value={formulaire.dateEcheance} onChange={changer("dateEcheance")} />
          </Field>
          <Field label="TVA (%)">
            <input
              type="number"
              min="0"
              max="100"
              step="0.01"
              value={formulaire.tauxTva}
              onChange={changer("tauxTva")}
            />
          </Field>
          <Field label="Remise globale (%)">
            <input
              type="number"
              min="0"
              max="100"
              step="0.01"
              value={formulaire.remiseGlobale}
              onChange={changer("remiseGlobale")}
            />
          </Field>
        </div>
        <div style={{ marginTop: 12 }}>
          <Field
            label="Objet du document"
            hint="Repris dans le PDF sous « Objet / Designation des travaux »."
          >
            <input value={formulaire.objet} onChange={changer("objet")} maxLength={300} />
          </Field>
        </div>
      </Card>

      <Card titre="Mentions du document">
        <div className="grid-2">
          {type === "DEVIS" && (
            <>
              <Field label="Validite du devis (jours)">
                <input
                  type="number"
                  min="0"
                  max="3650"
                  value={formulaire.validiteJours}
                  onChange={changer("validiteJours")}
                />
              </Field>
              <Field label="Delai estimatif">
                <input
                  value={formulaire.delaiEstimation}
                  onChange={changer("delaiEstimation")}
                  maxLength={120}
                />
              </Field>
              <Field label="Modalites de paiement">
                <input
                  value={formulaire.modalitesPaiement}
                  onChange={changer("modalitesPaiement")}
                  maxLength={255}
                />
              </Field>
            </>
          )}
          {type === "FACTURE" && (
            <>
              <Field label="Reference devis ou commande">
                <input
                  value={formulaire.referenceExterne}
                  onChange={changer("referenceExterne")}
                  maxLength={120}
                />
              </Field>
              <Field label="Mode de paiement">
                <input
                  value={formulaire.modePaiement}
                  onChange={changer("modePaiement")}
                  maxLength={120}
                />
              </Field>
              <Field label="Reference de paiement">
                <input
                  value={formulaire.referencePaiement}
                  onChange={changer("referencePaiement")}
                  maxLength={120}
                />
              </Field>
            </>
          )}
          {type === "BON_COMMANDE" && (
            <>
              <Field label="Lieu de livraison / execution">
                <input
                  value={formulaire.lieuLivraison}
                  onChange={changer("lieuLivraison")}
                  maxLength={255}
                />
              </Field>
              <Field label="Date souhaitee">
                <input
                  type="date"
                  value={formulaire.dateSouhaitee}
                  onChange={changer("dateSouhaitee")}
                />
              </Field>
              <Field label="Conditions de livraison">
                <input
                  value={formulaire.conditionsLivraison}
                  onChange={changer("conditionsLivraison")}
                  maxLength={500}
                />
              </Field>
            </>
          )}
        </div>
      </Card>

      <Card
        titre="Lignes du document"
        actions={
          <button type="button" className="btn btn-ghost btn-sm" onClick={ajouterLigne}>
            Ajouter une ligne
          </button>
        }
      >
        {articles.length === 0 && (
          <Empty titre="Aucun article au catalogue." description="Vous pouvez saisir des lignes libres." />
        )}
        <div className="table-wrap">
          <table className="table table-editeur">
            <thead>
              <tr>
                <th style={{ width: "22%" }}>Article</th>
                <th>Designation</th>
                <th style={{ width: 80 }}>Unite</th>
                <th style={{ width: 100 }}>Qte</th>
                <th style={{ width: 140 }}>Prix unitaire</th>
                <th style={{ width: 90 }}>Remise %</th>
                <th className="droite" style={{ width: 130 }}>
                  Total
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {lignes.map((ligne) => {
                const total =
                  Number(ligne.quantite || 0) *
                  Number(ligne.prixUnitaire || 0) *
                  (1 - Number(ligne.remise || 0) / 100);
                return (
                  <tr key={ligne.cle}>
                    <td>
                      <select
                        value={ligne.articleId}
                        onChange={(e) => changerLigne(ligne.cle, "articleId", e.target.value)}
                      >
                        <option value="">Ligne libre</option>
                        {articles.map((article) => (
                          <option key={article.id} value={article.id}>
                            {article.reference}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td>
                      <input
                        value={ligne.designation}
                        onChange={(e) => changerLigne(ligne.cle, "designation", e.target.value)}
                        placeholder="Designation"
                        maxLength={200}
                      />
                    </td>
                    <td>
                      <input
                        value={ligne.unite}
                        onChange={(e) => changerLigne(ligne.cle, "unite", e.target.value)}
                        placeholder="U"
                        maxLength={30}
                      />
                    </td>
                    <td>
                      <input
                        type="number"
                        min="0.001"
                        step="0.001"
                        value={ligne.quantite}
                        onChange={(e) => changerLigne(ligne.cle, "quantite", e.target.value)}
                      />
                    </td>
                    <td>
                      <input
                        type="number"
                        min="0"
                        step="0.01"
                        value={ligne.prixUnitaire}
                        onChange={(e) => changerLigne(ligne.cle, "prixUnitaire", e.target.value)}
                      />
                    </td>
                    <td>
                      <input
                        type="number"
                        min="0"
                        max="100"
                        step="0.01"
                        value={ligne.remise}
                        onChange={(e) => changerLigne(ligne.cle, "remise", e.target.value)}
                      />
                    </td>
                    <td className="droite mono">{montant(total)}</td>
                    <td className="droite">
                      <button
                        type="button"
                        className="icon-btn"
                        onClick={() => supprimerLigne(ligne.cle)}
                        aria-label="Supprimer la ligne"
                      >
                        ×
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>

        <div className="totaux">
          <div className="totaux-lignes">
            <span>Sous-total</span>
            <strong>{montant(totaux.sousTotal)}</strong>
            <span>Remise globale</span>
            <strong>− {montant(totaux.sousTotal - totaux.ht)}</strong>
            <span>TVA</span>
            <strong>{montant(totaux.tva)}</strong>
            <span className="totaux-total">Total TTC</span>
            <strong className="totaux-total">{montant(totaux.ttc)}</strong>
          </div>
        </div>
        <p className="muted">
          {lignes.length} ligne(s) — quantites affichees au total :{" "}
          {quantite(lignes.reduce((somme, ligne) => somme + Number(ligne.quantite || 0), 0))}
        </p>
      </Card>

      <Card titre="Notes et conditions">
        <div className="grid-2">
          <Field label="Notes internes / mentions">
            <textarea rows={3} value={formulaire.notes} onChange={changer("notes")} maxLength={2000} />
          </Field>
          <Field label="Conditions de paiement">
            <textarea
              rows={3}
              value={formulaire.conditions}
              onChange={changer("conditions")}
              maxLength={1000}
            />
          </Field>
        </div>
      </Card>

      <div className="barre-actions">
        <Link className="btn btn-ghost" to="/tableau-de-bord">
          Annuler
        </Link>
        <button
          type="button"
          className="btn btn-secondaire"
          onClick={() => enregistrer(false)}
          disabled={enregistrement}
        >
          {enregistrement ? "Enregistrement…" : "Enregistrer le brouillon"}
        </button>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => enregistrer(true)}
          disabled={enregistrement}
        >
          Enregistrer et emettre
        </button>
      </div>
    </>
  );
}
