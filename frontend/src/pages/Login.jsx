import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { Alert, Field } from "../components/ui.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export default function Login() {
  const { utilisateur, connecter } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [motDePasse, setMotDePasse] = useState("");
  const [erreur, setErreur] = useState("");
  const [envoi, setEnvoi] = useState(false);

  if (utilisateur) {
    return <Navigate to="/tableau-de-bord" replace />;
  }

  const soumettre = async (event) => {
    event.preventDefault();
    setErreur("");
    setEnvoi(true);
    try {
      await connecter(email.trim(), motDePasse);
      navigate("/tableau-de-bord", { replace: true });
    } catch (e) {
      setErreur(e.message);
    } finally {
      setEnvoi(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-panneau">
        <img className="auth-logo" src="/logo-renova.png" alt="RENOVA CONSULTING BTP" />
        <p className="eyebrow">RENOVA CONSULTING BTP S.A.U.</p>
        <h1>La gestion du showroom, des chantiers et de la tresorerie, au meme endroit.</h1>
        <p>
          Une seule application pour les ventes, les documents commerciaux, le stock et les
          operations de caisse. Chaque action reste tracee et accessible selon votre role.
        </p>
        <ul className="auth-liste">
          <li>Devis, factures, recus et bons de commande numerotes</li>
          <li>Stock disponible calcule a partir des mouvements</li>
          <li>Soldes de caisse et de banque mis a jour</li>
        </ul>
        <p className="auth-note">
          Version de lancement — socle commercial. Les modules chantiers, atelier et formation sont
          prevus dans les phases suivantes.
        </p>
      </div>

      <div className="auth-formulaire">
        <Link className="auth-retour" to="/">
          ← Retour au site
        </Link>
        <form className="auth-carte" onSubmit={soumettre}>
          <div className="brand brand-auth">
            <img className="brand-logo" src="/logo-renova.png" alt="" />
            <span>
              <strong>RENOVA</strong>
              <small>Gestion Pro</small>
            </span>
          </div>
          <h2>Connexion</h2>
          <p className="muted">Utilisez votre compte nominatif.</p>

          <Alert onClose={() => setErreur("")}>{erreur}</Alert>

          <Field label="Adresse email" required>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="username"
              placeholder="prenom.nom@renova-btp.com"
              required
            />
          </Field>
          <Field label="Mot de passe" required>
            <input
              type="password"
              value={motDePasse}
              onChange={(e) => setMotDePasse(e.target.value)}
              autoComplete="current-password"
              placeholder="••••••••"
              required
            />
          </Field>

          <button type="submit" className="btn btn-primary btn-bloc" disabled={envoi}>
            {envoi ? "Connexion…" : "Se connecter"}
          </button>

          <p className="auth-aide">
            Mot de passe oublie ? Contactez l'administrateur pour une reinitialisation.
          </p>
        </form>
      </div>
    </div>
  );
}
