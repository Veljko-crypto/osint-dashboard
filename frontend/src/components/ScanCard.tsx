import { ScanSummary } from "../api";
import "./ScanCard.css";

interface Props {
  scan: ScanSummary;
  onViewDetails: () => void;
  onDelete?: (id: number) => void;
}

function formatDate(iso?: string | null) {
  return iso ? new Date(iso).toLocaleString() : "—";
}

export function ScanCard({ scan, onViewDetails, onDelete }: Props) {
  return (
    <article className="scan-card" aria-labelledby={`scan-${scan.id}`}>
      <header className="scan-card__header">
        <h3 id={`scan-${scan.id}`} className="scan-card__title">
          {scan.domain}
        </h3>
        <span className={`badge badge--${scan.status.toLowerCase()}`}>
          {scan.status}
        </span>
      </header>

      <div className="scan-card__body">
        <div className="scan-card__meta">
          <div className="meta-item">
            <div className="meta-label">Fixture label</div>
            <div className="meta-value">{scan.tool}</div>
          </div>

          <div className="meta-item">
            <div className="meta-label">Subdomains</div>
            <div className="meta-value">{scan.subdomainCount}</div>
          </div>

          <div className="meta-item">
            <div className="meta-label">Emails</div>
            <div className="meta-value">{scan.emailCount}</div>
          </div>
        </div>

        <div className="scan-card__times">
          <div>
            <div className="meta-label">Started</div>
            <div className="meta-value">{formatDate(scan.startedAt)}</div>
          </div>
          <div>
            <div className="meta-label">Finished</div>
            <div className="meta-value">{formatDate(scan.finishedAt)}</div>
          </div>
        </div>
      </div>

      <footer className="scan-card__footer">
        <div className="scan-card__actions">
          <button className="btn btn--danger" onClick={() => {
            if (!onDelete) return;
            const ok = window.confirm(`Delete scan for ${scan.domain}?`);
            if (ok) onDelete(scan.id);
          }}>
            Delete
          </button>

          <button className="btn btn--primary" onClick={onViewDetails}>
            View details
          </button>
        </div>
      </footer>
    </article>
  );
}
