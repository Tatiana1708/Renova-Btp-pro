import { useCallback, useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { api } from "../api/client.js";
import PdfPreview from "../components/PdfPreview.jsx";
import {
  Alert,
  Badge,
  Card,
  Empty,
  Field,
  Loading,
  Modal,
  PageHeader,
} from "../components/ui.jsx";
import { TONS_STATUT, dateCourte, dateHeure, montant, quantite, aujourdHui } from "../utils/format.js";
import { useAuth } from "../context/AuthContext.jsx";

export default function DocumentDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { estAdmin } = useAuth();
  const [document, setDocument] = useState(null);
  const [paiements, setPaiements] = useState([]);
  const [comptes, setComptes] = useState([]);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [message, setMessage] = useState("");
  const [modalePaiement, setModalePaiement] = useState(false);
  const [paiement, setPaiement] = useState({ montant: "", compteId: "", date: aujourdHui(), modePaiement: "", reference: "" });
  const [modaleAnnulation, setModaleAnnulation] = useState(false);
  const [motif, setMotif] = useState("");
  const [traitement, setTraitement] = useState(false);
  const [apercu, setApercu] = useState(false);

  const charger = useCallback(async () => {
    try {
      setErreur("");
      const doc = await api(`/documents/${id}`);
      setDocument(doc);
      setPaiement((actuel) => ({ ...actuel, montant: String(doc.resteAPayer ?? "") }));
      if (doc.type === "FACTURE") {
        setPaiements(await api(`/documents/${id}/paiements`));
      }
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [id]);

  useEffect(() => {
    charger();
    api("/tresorerie/comptes").then(setComptes).catch(() => setComptes([]));
  }, [charger]);

  const action = async (chemin, corps, succes) => {
    setTraitement(true);
    setErreur("");
    try {
      await api(chemin, { method: "POST", body: corps });
      setMessage(succes);
      await charger();
    } catch (e) {
      setErreur(e.message);
    } finally {
      setTraitement(false);
    }
  };

  if (chargement) {
    return <Loading label="Chargement du document…" />;
  }

  if (!document) {
    return (
      <>
        <Alert onClose={() => setErreur("")}>{erreur}</Alert>
        <Empty titre="Document introuvable.">
          <Link className="btn btn-primary btn-sm" to="/tableau-de-bord">
            Retour au tableau de bord
          </Link>
        </Empty>
      </>
    );
  }

  const brouillon = document.statut === "BROUILLON";
  const peutPayer =
    document.type === "FACTURE" &&
    (document.statut === "EMIS" || document.statut === "PARTIELLEMENT_PAYE") &&
    Number(document.resteAPayer) > 0;
  const peutConvertir =
    document.type === "DEVIS" && (document.statut === "EMIS" || document.statut === "ACCEPTE");
  const peutAnnuler = document.type !== "RECU" && document.statut !== "ANNULE";

  const enregistrerPaiement = async (event) => {
    event.preventDefault();
    await action(
      `/documents/${id}/paiements`,
      {
        montant: Number(paiement.montant),
        compteId: Number(paiement.compteId),
        date: paiement.date || null,
        modePaiement: paiement.modePaiement || null,
        reference: paiement.reference || null,
      },
      "Paiement enregistre et recu genere."
    );
    setModalePaiement(false);
  };

  const annuler = async (event) => {
    event.preventDefault();
    await action(`/documents/${id}/annuler`, { motif }, "Document annule.");
    setModaleAnnulation(false);
    setMotif("");
  };

  const supprimer = async () => {
    if (!window.confirm("Supprimer definitivement ce brouillon ?")) return;
    try {
      await api(`/documents/${id}`, { method: "DELETE" });
      navigate("/tableau-de-bord");
    } catch (e) {
      setErreur(e.message);
    }
  };

  return (
    <>
      <PageHeader
        titre={`${document.typeLibelle} ${document.numero || "(brouillon)"}`}
        sousTitre={`Cree par ${document.creePar || "—"}${document.emisLe ? ` — emis le ${dateHeure(document.emisLe)}` : ""}`}
        actions={
          <>
            <Link className="btn btn-ghost" to={document.type === "RECU" ? "/recus" : `/${typeRoute(document.type)}`}>
              Retour a la liste
            </Link>
            <button type="button" className="btn btn-ghost" onClick={() => setApercu(true)}>
              Aperçu du PDF
            </button>
          </>
        }
      />

      <Alert onClose={() => setErreur("")}>{erreur}</Alert>
      <Alert tone="ok" onClose={() => setMessage("")}>
        {message}
      </Alert>

      <Card>
        <div className="entete-document">
          <div>
            <p className="eyebrow">Tiers</p>
            <h2>{document.partyNom || "—"}</h2>
            <p className="muted">
              {[document.partyCode, document.partyTelephone, document.partyEmail].filter(Boolean).join(" · ")}
            </p>
            {document.partyAdresse && <p className="muted">{document.partyAdresse}</p>}
          </div>
          <div className="entete-meta">
            <Badge tone={TONS_STATUT[document.statut]}>{document.statutLibelle}</Badge>
            <dl>
              <div>
                <dt>Date du document</dt>
                <dd>{dateCourte(document.dateDocument)}</dd>
              </div>
              <div>
                <dt>Echeance</dt>
                <dd>{dateCourte(document.dateEcheance)}</dd>
              </div>
              <div>
                <dt>Total TTC</dt>
                <dd>{montant(document.totalTtc)}</dd>
              </div>
              {document.type === "FACTURE" && (
                <div>
                  <dt>Reste a payer</dt>
                  <dd className={Number(document.resteAPayer) > 0 ? "texte-alerte" : ""}>
                    {montant(document.resteAPayer)}
                  </dd>
                </div>
              )}
              {document.parentNumero && (
                <div>
                  <dt>Document lie</dt>
                  <dd>
                    <Link className="lien" to={`/documents/${document.parentId}`}>
                      {document.parentNumero}
                    </Link>
                  </dd>
                </div>
              )}
            </dl>
          </div>
        </div>

        {document.motifAnnulation && (
          <Alert tone="danger">Motif d'annulation : {document.motifAnnulation}</Alert>
        )}

        <div className="notes-document">
          {document.objet && (
            <p>
              <strong>Objet :</strong> {document.objet}
            </p>
          )}
          {document.referenceExterne && (
            <p>
              <strong>Reference :</strong> {document.referenceExterne}
            </p>
          )}
          {document.validiteJours != null && (
            <p>
              <strong>Validite :</strong> {document.validiteJours} jours
            </p>
          )}
          {document.delaiEstimation && (
            <p>
              <strong>Delai estimatif :</strong> {document.delaiEstimation}
            </p>
          )}
          {document.modalitesPaiement && (
            <p>
              <strong>Modalites de paiement :</strong> {document.modalitesPaiement}
            </p>
          )}
          {document.modePaiement && (
            <p>
              <strong>Mode de paiement :</strong> {document.modePaiement}
            </p>
          )}
          {document.referencePaiement && (
            <p>
              <strong>Reference de paiement :</strong> {document.referencePaiement}
            </p>
          )}
          {document.lieuLivraison && (
            <p>
              <strong>Lieu de livraison :</strong> {document.lieuLivraison}
            </p>
          )}
          {document.dateSouhaitee && (
            <p>
              <strong>Date souhaitee :</strong> {dateCourte(document.dateSouhaitee)}
            </p>
          )}
          {document.conditionsLivraison && (
            <p>
              <strong>Conditions de livraison :</strong> {document.conditionsLivraison}
            </p>
          )}
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Designation</th>
                <th>Reference</th>
                <th className="droite">Qte</th>
                <th className="droite">P.U.</th>
                <th className="droite">Remise</th>
                <th className="droite">Total</th>
              </tr>
            </thead>
            <tbody>
              {document.lignes.map((ligne) => (
                <tr key={ligne.id}>
                  <td>{ligne.designation}</td>
                  <td className="mono">{ligne.articleReference || "—"}</td>
                  <td className="droite">
                    {quantite(ligne.quantite)} {ligne.unite || ""}
                  </td>
                  <td className="droite">{montant(ligne.prixUnitaire)}</td>
                  <td className="droite">{quantite(ligne.remise)}%</td>
                  <td className="droite">{montant(ligne.totalLigne)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="totaux">
          <div className="totaux-lignes">
            <span>Total HT</span>
            <strong>{montant(document.totalHt)}</strong>
            <span>TVA ({quantite(document.tauxTva)}%)</span>
            <strong>{montant(document.totalTva)}</strong>
            <span>Remise globale</span>
            <strong>{quantite(document.remiseGlobale)}%</strong>
            <span className="totaux-total">Total TTC</span>
            <strong className="totaux-total">{montant(document.totalTtc)}</strong>
            {document.type === "FACTURE" && (
              <>
                <span>Deja paye</span>
                <strong>{montant(document.montantPaye)}</strong>
                <span>Reste a payer</span>
                <strong>{montant(document.resteAPayer)}</strong>
              </>
            )}
          </div>
        </div>

        {(document.notes || document.conditions) && (
          <div className="notes-document">
            {document.conditions && (
              <p>
                <strong>Conditions :</strong> {document.conditions}
              </p>
            )}
            {document.notes && (
              <p>
                <strong>Notes :</strong> {document.notes}
              </p>
            )}
          </div>
        )}
      </Card>

      <Card titre="Actions">
        <div className="actions-document">
          {brouillon && (
            <>
              <Link className="btn btn-secondaire" to={`/documents/${id}/modifier`}>
                Modifier le brouillon
              </Link>
              <button
                type="button"
                className="btn btn-primary"
                disabled={traitement}
                onClick={() => action(`/documents/${id}/emettre`, undefined, "Document emis et numerote.")}
              >
                Emettre le document
              </button>
              {estAdmin && (
                <button type="button" className="btn btn-danger" onClick={supprimer}>
                  Supprimer le brouillon
                </button>
              )}
            </>
          )}

          {peutConvertir && !brouillon && (
            <button
              type="button"
              className="btn btn-primary"
              disabled={traitement}
              onClick={async () => {
                setTraitement(true);
                setErreur("");
                try {
                  const facture = await api(`/documents/${id}/convertir-facture`, { method: "POST" });
                  navigate(`/documents/${facture.id}`);
                } catch (e) {
                  setErreur(e.message);
                } finally {
                  setTraitement(false);
                }
              }}
            >
              Convertir en facture
            </button>
          )}

          {peutPayer && (
            <button type="button" className="btn btn-primary" onClick={() => setModalePaiement(true)}>
              Enregistrer un paiement
            </button>
          )}

          {peutAnnuler && !brouillon && (
            <button type="button" className="btn btn-danger" onClick={() => setModaleAnnulation(true)}>
              Annuler le document
            </button>
          )}
        </div>
        {!brouillon && document.type === "BON_COMMANDE" && (
          <p className="muted">Le bon de commande engage le fournisseur ; la reception se saisit en mouvement de stock.</p>
        )}
        {document.type === "FACTURE" && document.statut === "EMIS" && (
          <p className="muted">La sortie de stock est enregistree automatiquement a l'emission de la facture.</p>
        )}
      </Card>

      {document.type === "FACTURE" && (
        <Card titre="Paiements et recus">
          {paiements.length === 0 ? (
            <Empty titre="Aucun paiement enregistre." />
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Recu</th>
                    <th>Date</th>
                    <th className="droite">Montant</th>
                    <th>Statut</th>
                  </tr>
                </thead>
                <tbody>
                  {paiements.map((recu) => (
                    <tr key={recu.id}>
                      <td>
                        <Link className="lien-fort" to={`/documents/${recu.id}`}>
                          {recu.numero}
                        </Link>
                      </td>
                      <td>{dateCourte(recu.dateDocument)}</td>
                      <td className="droite">{montant(recu.totalTtc)}</td>
                      <td>
                        <Badge tone={TONS_STATUT[recu.statut]}>{recu.statutLibelle}</Badge>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      )}

      {apercu && (
        <PdfPreview
          chemin={`/documents/${id}/pdf`}
          titre={`Aperçu ${document.numero || "du document"}`}
          nomFichier={`${document.numero || "document"}.pdf`}
          onClose={() => setApercu(false)}
        />
      )}

      {modalePaiement && (
        <Modal titre="Enregistrer un paiement" onClose={() => setModalePaiement(false)}>
          <form onSubmit={enregistrerPaiement} className="formulaire">
            <p className="muted">
              Reste a payer : <strong>{montant(document.resteAPayer)}</strong>
            </p>
            <Field label="Montant encaisse" required>
              <input
                type="number"
                min="0.01"
                step="0.01"
                max={document.resteAPayer}
                value={paiement.montant}
                onChange={(e) => setPaiement({ ...paiement, montant: e.target.value })}
                required
              />
            </Field>
            <Field label="Compte de tresorerie" required>
              <select
                value={paiement.compteId}
                onChange={(e) => setPaiement({ ...paiement, compteId: e.target.value })}
                required
              >
                <option value="">— Selectionner —</option>
                {comptes
                  .filter((compte) => compte.actif)
                  .map((compte) => (
                    <option key={compte.id} value={compte.id}>
                      {compte.nom} — solde {montant(compte.solde)}
                    </option>
                  ))}
              </select>
            </Field>
            <div className="grid-2">
              <Field label="Date">
                <input
                  type="date"
                  value={paiement.date}
                  onChange={(e) => setPaiement({ ...paiement, date: e.target.value })}
                />
              </Field>
              <Field label="Mode de paiement">
                <input
                  value={paiement.modePaiement}
                  onChange={(e) => setPaiement({ ...paiement, modePaiement: e.target.value })}
                  placeholder="Especes, virement, cheque…"
                />
              </Field>
            </div>
            <Field label="Reference de la piece">
              <input
                value={paiement.reference}
                onChange={(e) => setPaiement({ ...paiement, reference: e.target.value })}
              />
            </Field>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModalePaiement(false)}>
                Annuler
              </button>
              <button type="submit" className="btn btn-primary" disabled={traitement}>
                {traitement ? "Enregistrement…" : "Encaisser"}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {modaleAnnulation && (
        <Modal titre="Annuler le document" onClose={() => setModaleAnnulation(false)}>
          <form onSubmit={annuler} className="formulaire">
            <p className="muted">
              L'annulation est tracee dans le journal d'audit et ne supprime pas le document.
              {document.type === "FACTURE" && " Le stock sorti sera reintegre."}
            </p>
            <Field label="Motif d'annulation" required>
              <textarea
                rows={3}
                value={motif}
                onChange={(e) => setMotif(e.target.value)}
                required
                maxLength={500}
              />
            </Field>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModaleAnnulation(false)}>
                Retour
              </button>
              <button type="submit" className="btn btn-danger" disabled={traitement}>
                Confirmer l'annulation
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}

function typeRoute(type) {
  return (
    {
      DEVIS: "devis",
      FACTURE: "factures",
      RECU: "recus",
      BON_COMMANDE: "bons-commande",
    }[type] || ""
  );
}
