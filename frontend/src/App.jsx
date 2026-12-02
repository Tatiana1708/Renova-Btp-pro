import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout.jsx";
import { useAuth } from "./context/AuthContext.jsx";
import Login from "./pages/Login.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import PartiesPage from "./pages/PartiesPage.jsx";
import ArticlesPage from "./pages/ArticlesPage.jsx";
import DocumentsPage from "./pages/DocumentsPage.jsx";
import DocumentEditorPage from "./pages/DocumentEditorPage.jsx";
import DocumentDetailPage from "./pages/DocumentDetailPage.jsx";
import TresoreriePage from "./pages/TresoreriePage.jsx";
import ParametresPage from "./pages/ParametresPage.jsx";
import UtilisateursPage from "./pages/UtilisateursPage.jsx";
import JournalPage from "./pages/JournalPage.jsx";
import SitePublic from "./pages/SitePublic.jsx";

function RequireAuth({ children }) {
  const { utilisateur } = useAuth();
  return utilisateur ? children : <Navigate to="/login" replace />;
}

function RequireAdmin({ children }) {
  const { estAdmin } = useAuth();
  return estAdmin ? children : <Navigate to="/tableau-de-bord" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<SitePublic />} />
      <Route path="/login" element={<Login />} />

      <Route
        element={
          <RequireAuth>
            <Layout />
          </RequireAuth>
        }
      >
        <Route path="/tableau-de-bord" element={<Dashboard />} />
        <Route path="/clients" element={<PartiesPage type="CLIENT" />} />
        <Route path="/fournisseurs" element={<PartiesPage type="FOURNISSEUR" />} />
        <Route path="/articles" element={<ArticlesPage />} />
        <Route path="/devis" element={<DocumentsPage type="DEVIS" />} />
        <Route path="/factures" element={<DocumentsPage type="FACTURE" />} />
        <Route path="/recus" element={<DocumentsPage type="RECU" />} />
        <Route path="/bons-commande" element={<DocumentsPage type="BON_COMMANDE" />} />
        <Route path="/documents/nouveau" element={<DocumentEditorPage />} />
        <Route path="/documents/:id" element={<DocumentDetailPage />} />
        <Route path="/documents/:id/modifier" element={<DocumentEditorPage />} />
        <Route path="/tresorerie" element={<TresoreriePage />} />
        <Route path="/parametres" element={<ParametresPage />} />
        <Route
          path="/utilisateurs"
          element={
            <RequireAdmin>
              <UtilisateursPage />
            </RequireAdmin>
          }
        />
        <Route
          path="/journal"
          element={
            <RequireAdmin>
              <JournalPage />
            </RequireAdmin>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
