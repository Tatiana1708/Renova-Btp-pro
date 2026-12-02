import { useEffect, useState } from "react";
import { fetchFile, saveBlob } from "../api/client.js";
import { Alert, Loading, Modal } from "./ui.jsx";

/**
 * Aperçu d'un PDF protégé avant téléchargement.
 * Le fichier est chargé avec le jeton de session puis affiché via un blob local.
 */
export default function PdfPreview({ chemin, titre, nomFichier, onClose }) {
  const [url, setUrl] = useState("");
  const [blob, setBlob] = useState(null);
  const [nom, setNom] = useState(nomFichier || "document.pdf");
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState("");

  useEffect(() => {
    let annule = false;
    let objectUrl = "";

    (async () => {
      try {
        const fichier = await fetchFile(chemin);
        if (annule) return;
        objectUrl = URL.createObjectURL(fichier.blob);
        setBlob(fichier.blob);
        setNom(fichier.nom || nomFichier || "document.pdf");
        setUrl(objectUrl);
      } catch (e) {
        if (!annule) setErreur(e.message);
      } finally {
        if (!annule) setChargement(false);
      }
    })();

    return () => {
      annule = true;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [chemin, nomFichier]);

  useEffect(() => {
    const fermer = (event) => {
      if (event.key === "Escape") onClose();
    };
    window.addEventListener("keydown", fermer);
    return () => window.removeEventListener("keydown", fermer);
  }, [onClose]);

  return (
    <Modal
      titre={titre || "Aperçu du PDF"}
      taille="xl"
      onClose={onClose}
      pied={
        <>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Fermer
          </button>
          {url && (
            <a className="btn btn-ghost" href={url} target="_blank" rel="noopener noreferrer">
              Ouvrir dans un onglet
            </a>
          )}
          <button
            type="button"
            className="btn btn-primary"
            disabled={!blob}
            onClick={() => saveBlob(blob, nom)}
          >
            Télécharger le PDF
          </button>
        </>
      }
    >
      <Alert onClose={() => setErreur("")}>{erreur}</Alert>
      {chargement ? (
        <Loading label="Préparation de l'aperçu…" />
      ) : url ? (
        <div className="pdf-apercu">
          <iframe className="pdf-frame" src={`${url}#view=FitH`} title={titre || "Aperçu PDF"} />
          <p className="muted pdf-apercu-note">
            L'aperçu s'affiche avant validation. Le fichier n'est enregistré qu'en cliquant sur
            « Télécharger le PDF ».
          </p>
        </div>
      ) : null}
    </Modal>
  );
}
