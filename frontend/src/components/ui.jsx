export function Card({ titre, actions, children, className = "" }) {
  return (
    <section className={`card ${className}`.trim()}>
      {(titre || actions) && (
        <header className="card-head">
          {titre && <h2>{titre}</h2>}
          {actions && <div className="card-actions">{actions}</div>}
        </header>
      )}
      {children}
    </section>
  );
}

export function PageHeader({ titre, sousTitre, actions }) {
  return (
    <header className="page-head">
      <div>
        <p className="eyebrow">RENOVA GESTION PRO</p>
        <h1>{titre}</h1>
        {sousTitre && <p className="page-sub">{sousTitre}</p>}
      </div>
      {actions && <div className="page-actions">{actions}</div>}
    </header>
  );
}

export function Badge({ tone = "neutral", children }) {
  return <span className={`badge badge-${tone}`}>{children}</span>;
}

export function Alert({ tone = "danger", children, onClose }) {
  if (!children) return null;
  return (
    <div className={`alert alert-${tone}`} role={tone === "danger" ? "alert" : "status"}>
      <span>{children}</span>
      {onClose && (
        <button type="button" className="alert-close" onClick={onClose} aria-label="Fermer">
          ×
        </button>
      )}
    </div>
  );
}

export function Field({ label, children, hint, required }) {
  return (
    <label className="field">
      <span className="field-label">
        {label}
        {required && <em> *</em>}
      </span>
      {children}
      {hint && <small className="hint">{hint}</small>}
    </label>
  );
}

export function Modal({ titre, onClose, children, taille = "md", pied }) {
  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={onClose}>
      <div
        className={`modal modal-${taille}`}
        role="dialog"
        aria-modal="true"
        aria-label={titre}
        onMouseDown={(event) => event.stopPropagation()}
      >
        <header className="modal-head">
          <h2>{titre}</h2>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Fermer">
            ×
          </button>
        </header>
        <div className="modal-body">{children}</div>
        {pied && <footer className="modal-foot">{pied}</footer>}
      </div>
    </div>
  );
}

export function Empty({ titre, description, children }) {
  return (
    <div className="empty">
      <p className="empty-titre">{titre}</p>
      {description && <p>{description}</p>}
      {children}
    </div>
  );
}

export function Loading({ label = "Chargement…" }) {
  return (
    <div className="loading">
      <span className="spinner" aria-hidden="true" />
      {label}
    </div>
  );
}

export function Stat({ label, valeur, note, tone = "" }) {
  return (
    <div className={`stat ${tone}`.trim()}>
      <p className="stat-label">{label}</p>
      <p className="stat-valeur">{valeur}</p>
      {note && <p className="stat-note">{note}</p>}
    </div>
  );
}

export function Pagination({ page, totalPages, onChange }) {
  if (!totalPages || totalPages <= 1) return null;
  return (
    <div className="pagination">
      <button
        type="button"
        className="btn btn-ghost btn-sm"
        disabled={page <= 0}
        onClick={() => onChange(page - 1)}
      >
        Précédent
      </button>
      <span>
        Page {page + 1} / {totalPages}
      </span>
      <button
        type="button"
        className="btn btn-ghost btn-sm"
        disabled={page + 1 >= totalPages}
        onClick={() => onChange(page + 1)}
      >
        Suivant
      </button>
    </div>
  );
}
