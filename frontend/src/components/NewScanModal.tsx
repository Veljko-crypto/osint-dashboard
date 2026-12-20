import { useState } from "react";
import { NewScanRequest, ScanTool } from "../api";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onCreate: (req: NewScanRequest) => Promise<void>;
}

export function NewScanModal({ isOpen, onClose, onCreate }: Props) {
  const domain = "example.org";
  const [tool, setTool] = useState<ScanTool>("THE_HARVESTER");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!domain.trim()) {
      setError("Domain is required");
      return;
    }

    setLoading(true);
    try {
      await onCreate({ domain: domain.trim(), tool });

      onClose();
    } catch (err: any) {
      setError(err?.message ?? "Failed to create scan");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop">
      <div className="modal">
        <h2>New demo report</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Domain
            <input readOnly value="example.org" />
          </label>

          <label>
            Fixture label
            <select
              value={tool}
              onChange={(e) =>
                setTool(e.target.value as unknown as ScanTool)
              }
            >
              <option value="THE_HARVESTER">theHarvester</option>
              <option value="AMASS">amass</option>
            </select>
          </label>

          {error && <p className="error">{error}</p>}

          <div className="actions">
            <button type="button" onClick={onClose} disabled={loading}>
              Cancel
            </button>
            <button type="submit" disabled={loading}>
              {loading ? "Starting…" : "Create demo report"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
