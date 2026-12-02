import { useEffect, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

const ICONES = {
  tableau: "M4 13h6V4H4v9Zm0 7h6v-5H4v5Zm10 0h6V11h-6v9Zm0-16v5h6V4h-6Z",
  clients: "M16 19v-1a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v1M9 10a3 3 0 1 0 0-6 3 3 0 0 0 0 6Zm13 9v-1a4 4 0 0 0-3-3.87M16 4.13A4 4 0 0 1 19 8a4 4 0 0 1-3 3.87",
  fournisseurs: "M3 7h13v9H3zM16 10h3l2 3v3h-5M6 19a2 2 0 1 0 0-4 2 2 0 0 0 0 4Zm11 0a2 2 0 1 0 0-4 2 2 0 0 0 0 4Z",
  stock: "M21 8 12 3 3 8l9 5 9-5ZM3 8v8l9 5 9-5V8M12 13v8",
  devis: "M7 3h7l5 5v13H7zM14 3v5h5M10 13h6M10 17h6",
  factures: "M6 3h9l4 4v14H6zM15 3v4h4M9 12h7M9 16h4",
  recus: "M5 3h14v18l-3-2-2 2-2-2-2 2-2-2-3 2V3ZM9 8h6M9 12h6",
  bons: "M4 5h11l4 4v10H4zM15 5v4h4M8 13h7M8 16h4",
  tresorerie: "M3 7h16a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7Zm0 0V6a2 2 0 0 1 2-2h11M16 13h.01",
  parametres: "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6Zm8-3a8 8 0 0 0-.1-1l2-1.6-2-3.4-2.4 1a8 8 0 0 0-1.7-1L15.5 3h-4l-.3 2.6a8 8 0 0 0-1.7 1l-2.4-1-2 3.4L7 11a8 8 0 0 0 0 2l-2 1.6 2 3.4 2.4-1a8 8 0 0 0 1.7 1l.3 2.6h4l.3-2.6a8 8 0 0 0 1.7-1l2.4 1 2-3.4L20 13a8 8 0 0 0 .1-1Z",
  utilisateurs: "M17 21v-2a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v2M10 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm11 10v-2a4 4 0 0 0-3-3.87M16 3.13A4 4 0 0 1 16 11",
  journal: "M5 4h14v16H5zM9 8h6M9 12h6M9 16h3M3 4h2M3 20h2",
  menu: "M4 7h16M4 12h16M4 17h16",
  fermer: "M6 6l12 12M18 6 6 18",
};

export function Icone({ nom, taille = 18 }) {
  return (
    <svg
      width={taille}
      height={taille}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.7"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d={ICONES[nom] || ICONES.tableau} />
    </svg>
  );
}

const SECTIONS = [
  {
    titre: "Pilotage",
    liens: [{ to: "/tableau-de-bord", label: "Tableau de bord", icone: "tableau", end: true }],
  },
  {
    titre: "Commercial",
    liens: [
      { to: "/clients", label: "Clients", icone: "clients" },
      { to: "/fournisseurs", label: "Fournisseurs", icone: "fournisseurs" },
      { to: "/devis", label: "Devis", icone: "devis" },
      { to: "/factures", label: "Factures", icone: "factures" },
      { to: "/recus", label: "Recus", icone: "recus" },
      { to: "/bons-commande", label: "Bons de commande", icone: "bons" },
    ],
  },
  {
    titre: "Operations",
    liens: [
      { to: "/articles", label: "Articles & stock", icone: "stock" },
      { to: "/tresorerie", label: "Tresorerie", icone: "tresorerie" },
    ],
  },
  {
    titre: "Administration",
    liens: [
      { to: "/utilisateurs", label: "Utilisateurs", icone: "utilisateurs", admin: true },
      { to: "/journal", label: "Journal d'audit", icone: "journal", admin: true },
      { to: "/parametres", label: "Parametres", icone: "parametres" },
    ],
  },
];

export default function Layout() {
  const { utilisateur, estAdmin, deconnecter } = useAuth();
  const [menuOuvert, setMenuOuvert] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    setMenuOuvert(false);
  }, [location.pathname]);

  const quitter = () => {
    deconnecter();
    navigate("/login", { replace: true });
  };

  return (
    <div className={`app ${menuOuvert ? "menu-ouvert" : ""}`}>
      <button
        type="button"
        className="menu-toggle"
        onClick={() => setMenuOuvert((valeur) => !valeur)}
        aria-label={menuOuvert ? "Fermer le menu" : "Ouvrir le menu"}
        aria-expanded={menuOuvert}
        aria-controls="menu-principal"
      >
        <Icone nom={menuOuvert ? "fermer" : "menu"} taille={22} />
      </button>

      {menuOuvert && <div className="scrim" onClick={() => setMenuOuvert(false)} />}

      <aside id="menu-principal" className={`sidebar ${menuOuvert ? "open" : ""}`}>
        <div className="sidebar-tete">
          <div className="brand">
            <img className="brand-logo" src="/logo-renova.png" alt="RENOVA CONSULTING BTP" />
            <span>
              <strong>RENOVA</strong>
              <small>Gestion Pro</small>
            </span>
          </div>
          <button
            type="button"
            className="sidebar-fermer"
            onClick={() => setMenuOuvert(false)}
            aria-label="Fermer le menu"
          >
            <Icone nom="fermer" taille={18} />
          </button>
        </div>

        <nav>
          {SECTIONS.map((section) => {
            const liens = section.liens.filter((lien) => !lien.admin || estAdmin);
            if (liens.length === 0) return null;
            return (
              <div className="nav-section" key={section.titre}>
                <p className="nav-titre">{section.titre}</p>
                {liens.map((lien) => (
                  <NavLink
                    key={lien.to}
                    to={lien.to}
                    end={lien.end}
                    className={({ isActive }) => `nav-lien ${isActive ? "actif" : ""}`}
                  >
                    <Icone nom={lien.icone} />
                    {lien.label}
                  </NavLink>
                ))}
              </div>
            );
          })}
        </nav>

        <div className="sidebar-pied">
          <div className="user-chip">
            <span className="avatar">{utilisateur?.nom?.slice(0, 1).toUpperCase() || "?"}</span>
            <span>
              <strong>{utilisateur?.nom}</strong>
              <small>{estAdmin ? "Administrateur" : "Employe"}</small>
            </span>
          </div>
          <button type="button" className="btn btn-deconnexion" onClick={quitter}>
            Se deconnecter
          </button>
        </div>
      </aside>

      <main className="contenu">
        <Outlet />
      </main>
    </div>
  );
}
