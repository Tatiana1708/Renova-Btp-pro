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
import { dateCourte, montant, quantite } from "../utils/format.js";

const ARTICLE_VIDE = {
  reference: "",
  designation: "",
  unite: "U",
  categorie: "",
  prixUnitaire: "",
  prixAchat: "",
  seuilStock: "0",
  actif: true,
};

export default function ArticlesPage() {
  const [donnees, setDonnees] = useState({ contenu: [], totalPages: 0, total: 0 });
  const [categories, setCategories] = useState([]);
  const [recherche, setRecherche] = useState("");
  const [categorie, setCategorie] = useState("");
  const [alertesSeulement, setAlertesSeulement] = useState(false);
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");
  const [message, setMessage] = useState("");
  const [modalArticle, setModalArticle] = useState(null);
  const [formulaire, setFormulaire] = useState(ARTICLE_VIDE);
  const [enregistrement, setEnregistrement] = useState(false);
  const [mouvementArticle, setMouvementArticle] = useState(null);
  const [mouvements, setMouvements] = useState([]);
  const [mouvement, setMouvement] = useState({
    type: "ENTREE",
    quantite: "",
    motif: "",
    date: new Date().toISOString().slice(0, 10),
  });

  const charger = useCallback(async () => {
    setChargement(true);
    try {
      setErreur("");
      const resultat = await api(
        `/articles${query({
          recherche,
          categorie,
          alerteSeulement: alertesSeulement ? "true" : "",
          page,
          taille: 15,
        })}`
      );
      setDonnees(resultat);
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  }, [recherche, categorie, alertesSeulement, page]);

  useEffect(() => {
    charger();
  }, [charger]);

  useEffect(() => {
    api("/articles/categories").then(setCategories).catch(() => setCategories([]));
  }, []);

  const ouvrirCreation = () => {
    setFormulaire(ARTICLE_VIDE);
    setMessage("");
    setModalArticle({ mode: "creation" });
  };

  const ouvrirEdition = (article) => {
    setFormulaire({
      reference: article.reference,
      designation: article.designation,
      unite: article.unite,
      categorie: article.categorie || "",
      prixUnitaire: String(article.prixUnitaire ?? ""),
      prixAchat: article.prixAchat == null ? "" : String(article.prixAchat),
      seuilStock: String(article.seuilStock ?? 0),
      actif: article.actif,
    });
    setMessage("");
    setModalArticle({ mode: "edition", id: article.id });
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
      const corps = {
        ...formulaire,
        prixUnitaire: Number(formulaire.prixUnitaire || 0),
        prixAchat: formulaire.prixAchat === "" ? null : Number(formulaire.prixAchat),
        seuilStock: Number(formulaire.seuilStock || 0),
        categorie: formulaire.categorie || null,
      };
      if (modalArticle.mode === "creation") {
        await api("/articles", { method: "POST", body: corps });
        setMessage("Article cree.");
      } else {
        await api(`/articles/${modalArticle.id}`, { method: "PUT", body: corps });
        setMessage("Article mis a jour.");
      }
      setModalArticle(null);
      charger();
      api("/articles/categories").then(setCategories).catch(() => {});
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnregistrement(false);
    }
  };

  const ouvrirMouvements = async (article) => {
    setMouvementArticle(article);
    setMouvement({ type: "ENTREE", quantite: "", motif: "", date: new Date().toISOString().slice(0, 10) });
    setErreur("");
    try {
      setMouvements(await api(`/articles/${article.id}/mouvements`));
    } catch (e) {
      setMouvements([]);
      setErreur(e.message);
    }
  };

  const enregistrerMouvement = async (event) => {
    event.preventDefault();
    setErreur("");
    try {
      await api(`/articles/${mouvementArticle.id}/mouvements`, {
        method: "POST",
        body: {
          type: mouvement.type,
          quantite: Number(mouvement.quantite),
          motif: mouvement.motif || null,
          date: mouvement.date || null,
        },
      });
      setMessage("Mouvement de stock enregistre.");
      setMouvement((actuel) => ({ ...actuel, quantite: "", motif: "" }));
      await ouvrirMouvements(mouvementArticle);
      charger();
    } catch (e) {
      setErreur(e.message);
    }
  };

  return (
    <>
      <PageHeader
        titre="Articles & stock"
        sousTitre="Catalogue, seuils d'alerte et mouvements d'entree/sortie."
        actions={
          <>
            <button
              type="button"
              className="btn btn-ghost"
              onClick={() => downloadFile("/exports/articles", "articles.csv")}
            >
              Exporter
            </button>
            <button type="button" className="btn btn-primary" onClick={ouvrirCreation}>
              Nouvel article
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
            placeholder="Rechercher une reference, une designation…"
            value={recherche}
            onChange={(e) => {
              setRecherche(e.target.value);
              setPage(0);
            }}
          />
          <select
            value={categorie}
            onChange={(e) => {
              setCategorie(e.target.value);
              setPage(0);
            }}
          >
            <option value="">Toutes les categories</option>
            {categories.map((item) => (
              <option key={item} value={item}>
                {item}
              </option>
            ))}
          </select>
          <label className="case">
            <input
              type="checkbox"
              checked={alertesSeulement}
              onChange={(e) => {
                setAlertesSeulement(e.target.checked);
                setPage(0);
              }}
            />
            Sous le seuil uniquement
          </label>
        </div>

        {chargement ? (
          <Loading />
        ) : donnees.contenu.length === 0 ? (
          <Empty titre="Aucun article." description="Creez votre premier article pour suivre le stock." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Reference</th>
                  <th>Designation</th>
                  <th>Categorie</th>
                  <th className="droite">Prix unitaire</th>
                  <th className="droite">Stock</th>
                  <th className="droite">Seuil</th>
                  <th>Etat</th>
                  <th className="droite">Actions</th>
                </tr>
              </thead>
              <tbody>
                {donnees.contenu.map((article) => (
                  <tr key={article.id}>
                    <td className="mono">{article.reference}</td>
                    <td>
                      <strong>{article.designation}</strong>
                      <small className="sous-texte">Unite : {article.unite}</small>
                    </td>
                    <td>{article.categorie || "—"}</td>
                    <td className="droite">{montant(article.prixUnitaire)}</td>
                    <td className={`droite ${article.enAlerte ? "texte-alerte" : ""}`}>
                      {quantite(article.quantiteStock)} {article.unite}
                    </td>
                    <td className="droite">{quantite(article.seuilStock)}</td>
                    <td>
                      {article.enAlerte ? (
                        <Badge tone="warn">Alerte</Badge>
                      ) : (
                        <Badge tone="ok">Disponible</Badge>
                      )}
                    </td>
                    <td className="droite actions-cellule">
                      <button type="button" className="btn btn-ghost btn-sm" onClick={() => ouvrirMouvements(article)}>
                        Mouvement
                      </button>
                      <button type="button" className="btn btn-ghost btn-sm" onClick={() => ouvrirEdition(article)}>
                        Modifier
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

      {modalArticle && (
        <Modal
          titre={modalArticle.mode === "creation" ? "Nouvel article" : "Modifier l'article"}
          onClose={() => setModalArticle(null)}
          taille="lg"
        >
          <form onSubmit={enregistrer} className="formulaire">
            <div className="grid-2">
              <Field label="Reference" required>
                <input value={formulaire.reference} onChange={changer("reference")} required maxLength={60} />
              </Field>
              <Field label="Categorie">
                <input value={formulaire.categorie} onChange={changer("categorie")} maxLength={80} />
              </Field>
              <Field label="Designation" required>
                <input value={formulaire.designation} onChange={changer("designation")} required maxLength={200} />
              </Field>
              <Field label="Unite" required hint="U, sac, m2, seau, barre…">
                <input value={formulaire.unite} onChange={changer("unite")} required maxLength={30} />
              </Field>
              <Field label="Prix de vente unitaire" required>
                <input
                  type="number"
                  min="0"
                  step="0.01"
                  value={formulaire.prixUnitaire}
                  onChange={changer("prixUnitaire")}
                  required
                />
              </Field>
              <Field label="Prix d'achat">
                <input
                  type="number"
                  min="0"
                  step="0.01"
                  value={formulaire.prixAchat}
                  onChange={changer("prixAchat")}
                />
              </Field>
              <Field label="Seuil d'alerte" required>
                <input
                  type="number"
                  min="0"
                  step="0.001"
                  value={formulaire.seuilStock}
                  onChange={changer("seuilStock")}
                  required
                />
              </Field>
              <Field label="Statut">
                <label className="case">
                  <input type="checkbox" checked={formulaire.actif} onChange={changer("actif")} />
                  Article actif
                </label>
              </Field>
            </div>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setModalArticle(null)}>
                Annuler
              </button>
              <button type="submit" className="btn btn-primary" disabled={enregistrement}>
                {enregistrement ? "Enregistrement…" : "Enregistrer"}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {mouvementArticle && (
        <Modal titre={`Stock — ${mouvementArticle.designation}`} onClose={() => setMouvementArticle(null)} taille="lg">
          <p className="muted">
            Stock disponible :{" "}
            <strong>
              {quantite(mouvementArticle.quantiteStock)} {mouvementArticle.unite}
            </strong>{" "}
            — seuil {quantite(mouvementArticle.seuilStock)}
          </p>
          <form onSubmit={enregistrerMouvement} className="formulaire">
            <div className="grid-2">
              <Field label="Type de mouvement" required>
                <select
                  value={mouvement.type}
                  onChange={(e) => setMouvement({ ...mouvement, type: e.target.value })}
                >
                  <option value="ENTREE">Entree (reception, retour)</option>
                  <option value="SORTIE">Sortie (vente, perte)</option>
                  <option value="AJUSTEMENT">Ajustement d'inventaire (+/-)</option>
                </select>
              </Field>
              <Field
                label="Quantite"
                required
                hint={mouvement.type === "AJUSTEMENT" ? "Valeur signee : 5 ou -3" : "Valeur positive"}
              >
                <input
                  type="number"
                  step="0.001"
                  value={mouvement.quantite}
                  onChange={(e) => setMouvement({ ...mouvement, quantite: e.target.value })}
                  required
                />
              </Field>
              <Field label="Date">
                <input
                  type="date"
                  value={mouvement.date}
                  onChange={(e) => setMouvement({ ...mouvement, date: e.target.value })}
                />
              </Field>
              <Field label="Motif">
                <input
                  value={mouvement.motif}
                  onChange={(e) => setMouvement({ ...mouvement, motif: e.target.value })}
                  maxLength={255}
                />
              </Field>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn-primary">
                Enregistrer le mouvement
              </button>
            </div>
          </form>

          <h3 className="sous-titre">Historique des mouvements</h3>
          {mouvements.length === 0 ? (
            <Empty titre="Aucun mouvement enregistre." />
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Type</th>
                    <th className="droite">Quantite</th>
                    <th>Motif</th>
                    <th>Document</th>
                  </tr>
                </thead>
                <tbody>
                  {mouvements.map((item) => (
                    <tr key={item.id}>
                      <td>{dateCourte(item.date)}</td>
                      <td>
                        <Badge tone={item.type === "SORTIE" ? "warn" : "ok"}>{item.type}</Badge>
                      </td>
                      <td className="droite">{quantite(item.quantite)}</td>
                      <td>{item.motif || "—"}</td>
                      <td>{item.documentNumero || "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Modal>
      )}
    </>
  );
}
