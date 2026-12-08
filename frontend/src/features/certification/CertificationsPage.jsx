import TruncatedText from '../../components/ui/TruncatedText.jsx'
import { DateTime, Alert, Badge, Button, Card, EmptyState, LoadingSpinner, PageHeader, Dialog, Textarea } from '../../components/ui/index.js'
import { useEffect, useMemo, useState } from "react";

import { useAuth } from "../auth/useAuth.js";
import { createCertificationService } from "./service.js";

export default function CertificationsPage() {
  const { request } = useAuth();
  const service = useMemo(() => createCertificationService(request), [request]);

  const [tab, setTab] = useState("eligible");
  const [eligible, setEligible] = useState({
    loading: true,
    data: [],
    error: "",
  });
  const [issued, setIssued] = useState({ loading: true, data: [], error: "" });
  const [notice, setNotice] = useState("");
  const [issueDialog, setIssueDialog] = useState(null);
  const [comments, setComments] = useState("");
  const [issuing, setIssuing] = useState(false);

  useEffect(() => {
    let active = true;
    service
      .listEligible()
      .then((data) => {
        if (active) setEligible({ loading: false, data, error: "" });
      })
      .catch((err) => {
        if (active)
          setEligible({ loading: false, data: [], error: err.message });
      });
    return () => {
      active = false;
    };
  }, [service]);

  useEffect(() => {
    let active = true;
    service
      .listCertificates()
      .then((data) => {
        if (active) setIssued({ loading: false, data, error: "" });
      })
      .catch((err) => {
        if (active) setIssued({ loading: false, data: [], error: err.message });
      });
    return () => {
      active = false;
    };
  }, [service]);

  function refresh() {
    setEligible({ loading: true, data: [], error: "" });
    setIssued({ loading: true, data: [], error: "" });
    service
      .listEligible()
      .then((data) => setEligible({ loading: false, data, error: "" }))
      .catch((err) =>
        setEligible({ loading: false, data: [], error: err.message }),
      );
    service
      .listCertificates()
      .then((data) => setIssued({ loading: false, data, error: "" }))
      .catch((err) =>
        setIssued({ loading: false, data: [], error: err.message }),
      );
  }

  async function handleIssue() {
    if (!issueDialog) return;
    setIssuing(true);
    try {
      await service.issueCertificate(issueDialog.userId, comments);
      setNotice("Certificate issued successfully.");
      setIssueDialog(null);
      setComments("");
      refresh();
    } catch (err) {
      // The UI could use a toast, but alert is fine for MVP flow
      alert(err.message);
    } finally {
      setIssuing(false);
    }
  }

  return (
    <div className="stack stack-lg">
      <PageHeader
        title="Certifications"
        description="Issue and manage barista certifications"
      />

      {notice && (
        <Alert tone="success" onDismiss={() => setNotice("")}>
          {notice}
        </Alert>
      )}

      <div className="row" style={{ gap: "0.5rem" }}>
        <Button
          variant={tab === "eligible" ? "primary" : "secondary"}
          onClick={() => setTab("eligible")}
        >
          Eligible Baristas
        </Button>
        <Button
          variant={tab === "issued" ? "primary" : "secondary"}
          onClick={() => setTab("issued")}
        >
          Issued Certificates
        </Button>
      </div>

      {tab === "eligible" && (
        <Card title="Eligible Baristas" headingLevel={2}>
          {eligible.loading && (
            <LoadingSpinner label="Loading eligible baristas" />
          )}
          {eligible.error && <Alert tone="error">{eligible.error}</Alert>}
          {!eligible.loading &&
            !eligible.error &&
            eligible.data.length === 0 && (
              <EmptyState
                title="No eligible baristas"
                description="No baristas have met the competency threshold yet."
              />
            )}
          {eligible.data.length > 0 && (
            <div className="table-region" role="region" aria-label="Certification records" tabIndex={0}><table className="table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Competency Score</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {eligible.data.map((b) => (
                  <tr key={b.userId}>
                    <td className="table-cell--text">{b.fullName}</td>
                    <td className="table-cell--identity"><TruncatedText value={b.email} /></td>
                    <td className="table-cell--number">
                      <Badge>{b.competencyScore.toFixed(1)}</Badge>
                    </td>
                    <td className="table-cell--actions">
                      <Button onClick={() => setIssueDialog(b)}>
                        Issue Certificate
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table></div>
          )}
        </Card>
      )}

      {tab === "issued" && (
        <Card title="Issued Certificates" headingLevel={2}>
          {issued.loading && <LoadingSpinner label="Loading certificates" />}
          {issued.error && <Alert tone="error">{issued.error}</Alert>}
          {!issued.loading && !issued.error && issued.data.length === 0 && (
            <EmptyState
              title="No certificates issued"
              description="Certificates will appear here once issued."
            />
          )}
          {issued.data.length > 0 && (
            <div className="table-region" role="region" aria-label="Certification records" tabIndex={0}><table className="table">
              <thead>
                <tr>
                  <th>Barista</th>
                  <th>Issued By</th>
                  <th>Issue Date</th>
                  <th>Comments</th>
                </tr>
              </thead>
              <tbody>
                {issued.data.map((c) => (
                  <tr key={c.id}>
                    <td className="table-cell--identity">
                      {c.baristaName}{" "}
                      <TruncatedText className="text-muted" value={c.baristaEmail ? `(${c.baristaEmail})` : ''} />
                    </td>
                    <td className="table-cell--text">{c.issuedByName}</td>
                    <td className="table-cell--date"><DateTime value={c.issueDate} /></td>
                    <td className="table-cell--text">{c.comments || "-"}</td>
                  </tr>
                ))}
              </tbody>
            </table></div>
          )}
        </Card>
      )}

      {issueDialog && (
        <Dialog
          open={!!issueDialog}
          title={`Issue Certificate to ${issueDialog.fullName}`}
          onClose={() => setIssueDialog(null)}
        >
          <div className="stack">
            <p>
              Confirm issuing a certification to{" "}
              <strong>{issueDialog.fullName}</strong> based on their competency
              score of <strong>{issueDialog.competencyScore.toFixed(1)}</strong>
              .
            </p>
            <Textarea
              label="Comments (Optional)"
              value={comments}
              onChange={(e) => setComments(e.target.value)}
              placeholder="Add any comments or notes..."
            />
            <div
              className="row"
              style={{ justifyContent: "flex-end", gap: "0.5rem" }}
            >
              <Button variant="secondary" onClick={() => setIssueDialog(null)}>
                Cancel
              </Button>
              <Button onClick={handleIssue} disabled={issuing}>
                {issuing ? "Issuing..." : "Issue Certificate"}
              </Button>
            </div>
          </div>
        </Dialog>
      )}
    </div>
  );
}
