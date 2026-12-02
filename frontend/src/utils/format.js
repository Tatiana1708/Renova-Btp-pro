const nombre = new Intl.NumberFormat("fr-FR", {
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
});

export function montant(valeur, devise = "FCFA") {
  const nombreFormate = nombre.format(Number(valeur || 0));
  return devise ? `${nombreFormate} ${devise}` : nombreFormate;
}

export function quantite(valeur) {
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 3 }).format(Number(valeur || 0));
}

export function dateCourte(iso) {
  if (!iso) return "—";
  const valeur = iso.length > 10 ? iso.slice(0, 10) : iso;
  const [annee, mois, jour] = valeur.split("-");
  if (!annee || !mois || !jour) return valeur;
  return `${jour}/${mois}/${annee}`;
}

export function dateHeure(iso) {
  if (!iso) return "—";
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toLocaleString("fr-FR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export const aujourdHui = () => new Date().toISOString().slice(0, 10);

export const LIBELLES_STATUT = {
  BROUILLON: "Brouillon",
  EMIS: "Emis",
  ACCEPTE: "Accepte",
  REFUSE: "Refuse",
  PARTIELLEMENT_PAYE: "Partiellement paye",
  PAYE: "Paye",
  ANNULE: "Annule",
};

export const TONS_STATUT = {
  BROUILLON: "neutral",
  EMIS: "info",
  ACCEPTE: "ok",
  REFUSE: "danger",
  PARTIELLEMENT_PAYE: "warn",
  PAYE: "ok",
  ANNULE: "danger",
};

export const TYPES_DOCUMENT = {
  DEVIS: { libelle: "Devis", libellePluriel: "Devis", prefixe: "DEV", typeTiers: "CLIENT" },
  FACTURE: { libelle: "Facture", libellePluriel: "Factures", prefixe: "FAC", typeTiers: "CLIENT" },
  RECU: { libelle: "Recu", libellePluriel: "Recus", prefixe: "REC", typeTiers: "CLIENT" },
  BON_COMMANDE: { libelle: "Bon de commande", libellePluriel: "Bons de commande", prefixe: "BC", typeTiers: "FOURNISSEUR" },
};
