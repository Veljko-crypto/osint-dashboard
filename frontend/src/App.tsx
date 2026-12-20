import { useEffect, useState } from "react";
import { api, NewScanRequest, ScanDetails, ScanSummary } from "./api";
import { NewScanModal } from "./components/NewScanModal";
import { ScanCard } from "./components/ScanCard";
import { ScanDetailsModal } from "./components/ScanDetailsModal";

function App() {
  const [scans, setScans] = useState<ScanSummary[]>([]);
  const [loading, setLoading] = useState(false);
  const [isNewScanOpen, setIsNewScanOpen] = useState(false);
  const [selectedScan, setSelectedScan] = useState<ScanDetails | null>(null);

  const loadScans = async () => {
    setLoading(true);
    try {
      const data = await api.listScans();
      setScans(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadScans();
  }, []);

  const handleCreateScan = async (req: NewScanRequest) => {
    const created = await api.createScan(req);
    setScans((prev) => [created, ...prev]);
  };

  const handleViewDetails = async (id: number) => {
    const details = await api.getScan(id);
    setSelectedScan(details);
  };

  const handleDelete = async (id: number) => {
    try {
      await api.deleteScan(id);
      setScans((prev) => prev.filter((s) => s.id !== id));
    } catch (err) {
      console.error("Failed to delete scan", err);
      alert("Failed to delete scan");
    }
  };

  return (
    <div className="app">
      <header className="header">
        <h1>OSINT Scanner</h1>
        <button onClick={() => setIsNewScanOpen(true)}>New demo report</button>
      </header>

      {loading && <p>Loading scans…</p>}

      <main className="scan-grid">
        {scans.map((scan) => (
          <ScanCard
            key={scan.id}
            scan={scan}
            onViewDetails={() => handleViewDetails(scan.id)}
            onDelete={handleDelete}
          />
        ))}
        {scans.length === 0 && !loading && <p>No scans yet. Start one!</p>}
      </main>

      <NewScanModal
        isOpen={isNewScanOpen}
        onClose={() => setIsNewScanOpen(false)}
        onCreate={handleCreateScan}
      />

      <ScanDetailsModal
        scan={selectedScan}
        onClose={() => setSelectedScan(null)}
        onDelete={handleDelete}
      />
    </div>
  );
}

export default App;
