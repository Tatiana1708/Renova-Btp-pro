import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { api, clearSession, setSession, storedUser } from "../api/client.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [utilisateur, setUtilisateur] = useState(storedUser());

  const deconnecter = useCallback(() => {
    clearSession();
    setUtilisateur(null);
  }, []);

  useEffect(() => {
    const onUnauthorized = () => setUtilisateur(null);
    window.addEventListener("renova:unauthorized", onUnauthorized);
    return () => window.removeEventListener("renova:unauthorized", onUnauthorized);
  }, []);

  const connecter = useCallback(async (email, motDePasse) => {
    const reponse = await api("/auth/login", {
      method: "POST",
      body: { email, motDePasse },
    });
    setSession(reponse.token, reponse.utilisateur);
    setUtilisateur(reponse.utilisateur);
    return reponse.utilisateur;
  }, []);

  const valeur = useMemo(
    () => ({
      utilisateur,
      estAdmin: utilisateur?.role === "ADMIN",
      connecter,
      deconnecter,
    }),
    [utilisateur, connecter, deconnecter]
  );

  return <AuthContext.Provider value={valeur}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const contexte = useContext(AuthContext);
  if (!contexte) {
    throw new Error("useAuth doit etre utilise dans AuthProvider.");
  }
  return contexte;
}
