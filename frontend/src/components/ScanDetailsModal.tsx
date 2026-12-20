import React, { useMemo, useState } from "react";
import { ScanDetails } from "../api";

interface Props {
  scan: ScanDetails | null;
  onClose: () => void;
  onDelete?: (id: number) => void;
}

export function ScanDetailsModal({ scan, onClose, onDelete }: Props) {
  return scan ? <ReportDetails key={scan.id} scan={scan} onClose={onClose} onDelete={onDelete} /> : null;
}

function ReportDetails({ scan, onClose, onDelete }: Props & { scan: ScanDetails }) {

  const handleDelete = () => {
    if (!onDelete) return;
    const ok = window.confirm(`Delete scan for ${scan.domain}?`);
    if (!ok) return;
    onDelete(scan.id);
    onClose();
  };
  const [filter, setFilter] = useState("");

  const raw = scan.rawOutput ?? "";

  const highlightedHtml = useMemo(() => {
    if (!filter) {
      return escapeHtml(raw);
    }

    const escapedFilterForTest = escapeRegExp(filter);
    const checkRe = new RegExp(`(${escapedFilterForTest})`, "i");

    const escapedHtmlFilter = escapeHtml(filter);
    const escapedFilterForReplace = escapeRegExp(escapedHtmlFilter);
    const replaceRe = new RegExp(`(${escapedFilterForReplace})`, "gi");

    const lines = raw.split(/\r\n|\r|\n/);
    const matchedLines = lines.filter((line) => checkRe.test(line));

    if (matchedLines.length === 0) {
      return escapeHtml("No matches found.");
    }

    const processed = matchedLines
      .map((line) => {
        const escapedLine = escapeHtml(line);
        return escapedLine.replace(replaceRe, "<mark>$1</mark>");
      })
      .join("\n");

    return processed;
  }, [raw, filter]);

  function escapeHtml(s: string) {
    return s
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/\"/g, "&quot;")
      .replace(/'/g, "&#039;");
  }

  function escapeRegExp(s: string) {
    return s.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  return (
    <div className="modal-backdrop">
      <div className="modal large" role="dialog" aria-modal="true">
        <button
          className="modal__close"
          aria-label={`Close dialog for ${scan.domain}`}
          title="Close"
          onClick={onClose}
        >
          ×
        </button>

        <h2>Scan details – {scan.domain}</h2>
        <p>Status: {scan.status}</p>
        <p>Fixture label: {scan.tool}</p>

        <h3>Subdomains ({scan.subdomains.length})</h3>
        {scan.subdomains.length === 0 && <p>No subdomains found.</p>}
        <ul>
          {scan.subdomains.map((s) => (
            <li key={s}>{s}</li>
          ))}
        </ul>

        <h3>Emails ({scan.emails.length})</h3>
        {scan.emails.length === 0 && <p>No emails found.</p>}
        <ul>
          {scan.emails.map((e) => (
            <li key={e}>{e}</li>
          ))}
        </ul>

        <h3>Raw output</h3>
        <div className="raw-filter">
          <input
            aria-label="Filter raw output"
            placeholder="Filter raw output (case-insensitive)"
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
          />
          {filter && (
            <button
              className="btn btn--link"
              onClick={() => setFilter("")}
              aria-label="Clear filter"
            >
              Clear
            </button>
          )}
        </div>

        <pre
          className="raw-output"
          dangerouslySetInnerHTML={{ __html: highlightedHtml || "No raw output available." }}
        />

        <div className="actions">
          <button className="btn btn--danger" onClick={handleDelete}>
            Delete
          </button>
          <button onClick={onClose}>Close</button>
        </div>
      </div>
    </div>
  );
}
