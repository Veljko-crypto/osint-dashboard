# OSINT Dashboard

**Kotlin · Spring Boot · H2 · React · TypeScript**

A report viewer for exploring the difference between a compact activity history and a detailed result. The public edition uses a deterministic fixture. It stores reports locally and performs no external reconnaissance.

## Explore the demo

Run `docker compose up --build` and open [localhost:3000](http://localhost:3000). Create a demo report, open its details and filter the raw text by `docs`. Close the report, refresh the page and reopen it from history. Delete the record to exercise the confirmation flow.

Every fixture uses the reserved domain `example.org`. The two tool labels illustrate the original report format. Both produce the same synthetic data.

| Summary | Detail |
| --- | --- |
| Domain, status and timestamps | Full report metadata |
| Two sample subdomains | `docs.example.org` and `status.example.org` |
| One contact | `demo@example.org` |
| Counts only in the list | Filterable report text in the modal |

## Code tour

1. [React application](frontend/src/App.tsx) keeps the report list and selected detail separate. Opening a card requests its full record.
2. [Details modal](frontend/src/components/ScanDetailsModal.tsx) filters lines, escapes HTML and highlights matching text.
3. [Kotlin service](backend/src/main/kotlin/com/ptbox/osint/service/ScanService.kt) persists a pending record, calls the [fixture provider](backend/src/main/kotlin/com/ptbox/osint/service/DemoRunner.kt) and saves the completed result.
4. [Persistence model](backend/src/main/kotlin/com/ptbox/osint/model/Scan.kt) stores timestamps, result collections and raw output. [Service tests](backend/src/test/kotlin/com/ptbox/osint/service/ScanServiceTest.kt) document the service contract.

## Scope and storage

The demo completes synchronously. The status model also describes running and failed reports. The H2 file lives in a local Docker volume. No saved database, third-party collection tools or credentials ship with this edition.

Both HTTP ports bind to loopback. Use synthetic inputs only. Stop with `docker compose down`. The volume retains demo history.
