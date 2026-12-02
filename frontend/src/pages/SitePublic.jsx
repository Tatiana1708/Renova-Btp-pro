import { Link } from "react-router-dom";
import { Icone } from "../components/Layout.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import "../site.css";

const SPECIALITES = ["Peinture", "Étanchéité", "Résine époxy", "Décoration", "Travaux BTP"];

const EXPERTISES = [
  {
    titre: "Peinture",
    texte:
      "Préparation des supports, application et finitions, en intérieur comme en extérieur, dans le respect du planning du chantier.",
  },
  {
    titre: "Étanchéité",
    texte:
      "Protection des toitures, terrasses et locaux humides contre les infiltrations, avec des systèmes adaptés au support.",
  },
  {
    titre: "Résine époxy",
    texte:
      "Sols techniques continus, résistants et faciles à entretenir pour le résidentiel, les commerces et les espaces professionnels.",
  },
  {
    titre: "Décoration",
    texte:
      "Conseil sur les teintes et les matières, mise en valeur des volumes pour un rendu cohérent avec l'usage prévu.",
  },
  {
    titre: "Travaux BTP",
    texte:
      "Interventions de second œuvre et accompagnement de chantier, en coordination avec les corps d'état présents.",
  },
];

const MODULES = [
  {
    icone: "devis",
    titre: "Documents commerciaux",
    texte: "Devis, factures, reçus et bons de commande numérotés.",
  },
  {
    icone: "clients",
    titre: "Clients et fournisseurs",
    texte: "Coordonnées, historique et exports centralisés.",
  },
  {
    icone: "stock",
    titre: "Articles et stock",
    texte: "Stock calculé à partir des mouvements, alertes de seuil.",
  },
  {
    icone: "tresorerie",
    titre: "Trésorerie",
    texte: "Comptes caisse et banque, recettes et dépenses.",
  },
  {
    icone: "tableau",
    titre: "Pilotage",
    texte: "Chiffre d'affaires, encours, soldes et évolution sur six mois.",
  },
  {
    icone: "journal",
    titre: "Rôles et traçabilité",
    texte: "Comptes nominatifs, droits par rôle et journal d'audit.",
  },
];

const TRACES = {
  pin: "M12 21s7-5.4 7-11a7 7 0 1 0-14 0c0 5.6 7 11 7 11Zm0-8.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5Z",
  telephone:
    "M6.6 3h3.1l1.5 4-2.1 1.5a11.4 11.4 0 0 0 5.4 5.4L16 11.8l4 1.5v3.1A2.6 2.6 0 0 1 17.3 19 15.6 15.6 0 0 1 4 5.7 2.6 2.6 0 0 1 6.6 3Z",
  whatsapp:
    "M20.5 11.6a8.4 8.4 0 0 1-12.4 7.4L3.5 20.5l1.6-4.5A8.5 8.5 0 1 1 20.5 11.6Zm-12.2 3.1c.4.8 1.9 2.3 2.7 2.6.9.4 2.4.1 2.9-.7l.3-.5-1.9-1-.6.6c-.6-.2-1.7-1.3-2-2l.6-.5-1-1.9-.6.2c-.9.5-1.1 2.1-.4 3.2Z",
  email: "M3.5 6.5h17v11h-17zM4 7l8 5.5L20 7",
};

function Picto({ nom }) {
  return (
    <svg
      width="17"
      height="17"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.7"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d={TRACES[nom]} />
    </svg>
  );
}

function Coordonnee({ icone, libelle, valeur, href, externe }) {
  const contenu = (
    <>
      <span className="site-coordonnee-ico">
        <Picto nom={icone} />
      </span>
      <span>
        <small>{libelle}</small>
        <strong>{valeur}</strong>
      </span>
    </>
  );

  if (!href) {
    return <div className="site-coordonnee">{contenu}</div>;
  }

  return (
    <a
      className="site-coordonnee"
      href={href}
      {...(externe ? { target: "_blank", rel: "noreferrer" } : {})}
    >
      {contenu}
    </a>
  );
}

export default function SitePublic() {
  const { utilisateur } = useAuth();
  const acces = "/tableau-de-bord";

  return (
    <div className="site">
      <header className="site-entete">
        <div className="site-conteneur site-entete-inner">
          <Link className="site-marque" to="/" aria-label="RENOVA CONSULTING BTP — accueil">
            <img src="/logo-renova.png" alt="" />
            <span>
              <strong>RENOVA</strong>
              <small>Consulting BTP</small>
            </span>
          </Link>

          <nav className="site-nav" aria-label="Navigation du site">
            <a href="#expertises">Expertises</a>
            <a href="#application">Espace de gestion</a>
            <a href="#contact">Contact</a>
          </nav>

          <Link className="btn btn-primary btn-sm" to={acces}>
            {utilisateur ? "Ouvrir l'application" : "Espace de gestion"}
          </Link>
        </div>
      </header>

      <main>
        <section className="site-hero">
          <div className="site-conteneur site-hero-inner">
            <div className="site-hero-texte">
              <p className="site-eyebrow">Entreprise BTP — Douala, Cameroun</p>
              <h1>Vision, expertise et innovation dans le BTP au Cameroun.</h1>
              <p>
                Peinture, étanchéité, résine époxy, décoration et travaux BTP : RENOVA CONSULTING BTP
                accompagne ses clients du showroom jusqu'au chantier, avec une exigence constante sur
                la finition.
              </p>
              <div className="site-actions">
                <a className="btn btn-primary" href="#expertises">
                  Découvrir nos expertises
                </a>
                <Link className="btn btn-ghost" to={acces}>
                  Accéder à l'espace de gestion
                </Link>
              </div>
              <p className="site-note">
                L'espace de gestion est réservé aux collaborateurs et administrateurs RENOVA.
              </p>
            </div>

            <div className="site-hero-visuel">
              <img
                src="/site-hero.jpg"
                alt="Chantier de rénovation : sol en résine époxy et murs fraîchement peints"
              />
              <div className="site-hero-etiquette">
                <span className="site-point" aria-hidden="true" />
                <span>
                  <strong>Akwa, Douala</strong>
                  <small>Showroom · Chantiers</small>
                </span>
              </div>
            </div>
          </div>
        </section>

        <div className="site-specialites">
          <div className="site-conteneur site-specialites-inner">
            {SPECIALITES.map((specialite) => (
              <span key={specialite}>{specialite}</span>
            ))}
          </div>
        </div>

        <section className="site-section" id="expertises">
          <div className="site-conteneur">
            <div className="site-section-tete">
              <p className="site-eyebrow">Nos métiers</p>
              <h2>Cinq spécialités, une même exigence de finition.</h2>
              <p>
                De la préparation du support aux dernières finitions, nos interventions couvrent les
                besoins courants de rénovation et de second œuvre.
              </p>
            </div>

            <div className="site-expertises">
              {EXPERTISES.map((expertise, index) => (
                <article className="site-expertise" key={expertise.titre}>
                  <span className="site-expertise-num">{String(index + 1).padStart(2, "0")}</span>
                  <h3>{expertise.titre}</h3>
                  <p>{expertise.texte}</p>
                </article>
              ))}
            </div>
          </div>
        </section>

        <section className="site-section site-espace" id="application">
          <div className="site-conteneur site-espace-inner">
            <div className="site-section-tete">
              <p className="site-eyebrow">Espace de gestion</p>
              <h2>Le suivi commercial et financier de l'entreprise, réuni dans une seule application.</h2>
              <p>
                Réservé à l'équipe, l'espace de gestion rassemble les ventes, les documents, le stock
                et la trésorerie. Chaque action est horodatée et rattachée à un compte nominatif.
              </p>
              <div className="site-actions">
                <Link className="btn site-btn-clair" to={acces}>
                  Ouvrir l'espace de gestion
                </Link>
                <Link className="btn site-btn-ligne" to="/login">
                  Se connecter
                </Link>
              </div>
              <p className="site-note">
                Version de lancement — socle commercial. Les modules chantiers, atelier et formation
                sont prévus dans les phases suivantes.
              </p>
            </div>

            <div className="site-modules">
              {MODULES.map((module) => (
                <div className="site-module" key={module.titre}>
                  <Icone nom={module.icone} taille={19} />
                  <span>
                    <strong>{module.titre}</strong>
                    <span>{module.texte}</span>
                  </span>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section className="site-section site-contact" id="contact">
          <div className="site-conteneur site-contact-inner">
            <div className="site-section-tete">
              <p className="site-eyebrow">Contact</p>
              <h2>Un projet de rénovation ou de travaux ?</h2>
              <p>
                Parlons de votre besoin : l'équipe vous oriente vers la solution adaptée et établit un
                devis pour votre chantier à Douala et dans ses environs.
              </p>
              <div className="site-contact-actions">
                <a
                  className="btn btn-primary"
                  href="mailto:renovaplus237consulting@gmail.com?subject=Demande%20de%20devis%20%E2%80%94%20site%20RENOVA"
                >
                  Demander un devis
                </a>
                <a
                  className="btn btn-ghost"
                  href="https://wa.me/237697184016?text=Bonjour%20RENOVA%2C%20je%20souhaite%20un%20devis."
                  target="_blank"
                  rel="noreferrer"
                >
                  Écrire sur WhatsApp
                </a>
              </div>
            </div>

            <div className="site-coordonnees">
              <Coordonnee icone="pin" libelle="Adresse" valeur="Akwa, Douala — Cameroun" />
              <Coordonnee
                icone="whatsapp"
                libelle="WhatsApp"
                valeur="697 184 016"
                href="https://wa.me/237697184016"
                externe
              />
              <Coordonnee icone="telephone" libelle="Appel" valeur="659 928 501" href="tel:+237659928501" />
              <Coordonnee
                icone="email"
                libelle="Email"
                valeur="renovaplus237consulting@gmail.com"
                href="mailto:renovaplus237consulting@gmail.com"
              />
            </div>
          </div>
        </section>
      </main>

      <footer className="site-pied">
        <div className="site-conteneur">
          <div className="site-pied-inner">
            <div className="site-pied-marque">
              <img src="/logo-renova.png" alt="" />
              <span>
                <strong>RENOVA CONSULTING BTP</strong>
                <small>Vision, expertise et innovation dans le BTP au Cameroun.</small>
              </span>
            </div>
            <nav className="site-pied-liens" aria-label="Liens de pied de page">
              <a href="#expertises">Expertises</a>
              <a href="#application">Espace de gestion</a>
              <a href="#contact">Contact</a>
              <Link to="/login">Connexion</Link>
            </nav>
          </div>
          <div className="site-pied-bas">
            <span>© 2026 RENOVA CONSULTING BTP — Douala, Cameroun.</span>
            <span>Site public · Accès équipe via l'espace de gestion.</span>
          </div>
        </div>
      </footer>
    </div>
  );
}
