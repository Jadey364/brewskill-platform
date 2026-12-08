import { DateTime, Alert, Button, Card, Dialog, EmptyState, Input, LoadingSpinner, PageHeader, Textarea } from '../../components/ui/index.js'
import { useEffect, useMemo, useState } from "react";

import { useAuth } from "../auth/useAuth.js";
import { createAssessmentService } from "./service.js";
import EvidenceMedia from "../practice/EvidenceMedia.jsx";

export default function AssessmentPage() {
  const { request } = useAuth();
  const service = useMemo(() => createAssessmentService(request), [request]);
  const [pending, setPending] = useState({
    loading: true,
    data: [],
    error: "",
  });
  const [assessDialog, setAssessDialog] = useState(null);
  const [scores, setScores] = useState({});
  const [totalScore, setTotalScore] = useState("");
  const [feedback, setFeedback] = useState("");
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    let active = true;
    service
      .listPending()
      .then((data) => {
        if (active) setPending({ loading: false, data, error: "" });
      })
      .catch((err) => {
        if (active)
          setPending({ loading: false, data: [], error: err.message });
      });
    return () => {
      active = false;
    };
  }, [service, notice]);

  async function openAssessDialog(id) {
    try {
      const evidence = await service.getPending(id);
      setAssessDialog(evidence);
      const initialScores = {};
      if (evidence && evidence.criteria) {
        evidence.criteria.forEach((c) => {
          initialScores[c.id] = "";
        });
      }
      setScores(initialScores);
      setTotalScore("");
      setFeedback("");
      setError("");
    } catch (err) {
      setError(err.message);
      setAssessDialog(null);
    }
  }

  async function handleSubmit() {
    setSubmitting(true);
    setError("");
    try {
      const criterionScores = Object.entries(scores).map(
        ([criterionId, scoreValue]) => ({
          criterionId: Number(criterionId),
          scoreValue: Number(scoreValue),
        }),
      );
      await service.submitAssessment({
        evidenceId: assessDialog.id,
        totalScore: Number(totalScore),
        feedback,
        criterionScores,
      });
      setNotice(
        `Assessment completed for ${assessDialog.baristaName}. Competency score recalculated.`,
      );
      setAssessDialog(null);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="stack stack-lg">
      <PageHeader
        title="Pending Assessments"
        description="Review practice evidence and assign scores."
      />
      {notice && (
        <Alert tone="success" onDismiss={() => setNotice("")}>
          {notice}
        </Alert>
      )}
      {error && !assessDialog && (
        <Alert tone="error" onDismiss={() => setError("")}>
          {error}
        </Alert>
      )}
      <Card title="Submissions Awaiting Review" headingLevel={2}>
        {pending.loading && <LoadingSpinner label="Loading pending evidence" />}
        {pending.error && <Alert tone="error">{pending.error}</Alert>}
        {!pending.loading && !pending.error && pending.data.length === 0 && (
          <EmptyState
            title="No pending assessments"
            description="All evidence has been assessed."
          />
        )}
        {pending.data.length > 0 && (
          <div className="table-region" role="region" aria-label="Practice submissions" tabIndex={0}><table className="table">
            <thead>
              <tr>
                <th>Barista</th>
                <th>Skill</th>
                <th>Submitted</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {pending.data.map((e) => (
                <tr key={e.id}>
                  <td className="table-cell--text">{e.baristaName}</td>
                  <td className="table-cell--text">{e.skillName}</td>
                  <td className="table-cell--date"><DateTime value={e.submissionDate} /></td>
                  <td className="table-cell--actions">
                    <Button onClick={() => openAssessDialog(e.id)}>
                      Assess
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table></div>
        )}
      </Card>
      {assessDialog && (
        <Dialog
          open={!!assessDialog}
          title={`Assess ${assessDialog.baristaName} - ${assessDialog.skillName}`}
          onClose={() => setAssessDialog(null)}
        >
          <div className="stack">
            <div>
              <p>
                <strong>Evidence:</strong>
              </p>
              <EvidenceMedia evidence={assessDialog} />
            </div>
            {assessDialog.notes && (
              <p>
                <strong>Notes:</strong> {assessDialog.notes}
              </p>
            )}
            <Card title="Criteria Scores" headingLevel={3}>
              <div className="stack">
                {assessDialog.criteria &&
                  assessDialog.criteria.map((c) => (
                    <Input
                      key={c.id}
                      label={`${c.name} (Max 100)`}
                      type="number"
                      required
                      value={scores[c.id]}
                      onChange={(e) =>
                        setScores({ ...scores, [c.id]: e.target.value })
                      }
                    />
                  ))}
              </div>
            </Card>
            <Input
              label="Total Score"
              type="number"
              required
              value={totalScore}
              onChange={(e) => setTotalScore(e.target.value)}
            />
            <Textarea
              label="Feedback"
              value={feedback}
              onChange={(e) => setFeedback(e.target.value)}
              placeholder="Constructive feedback for the barista..."
            />
            {error && <Alert tone="error">{error}</Alert>}
            <div
              className="row"
              style={{ justifyContent: "flex-end", gap: "0.5rem" }}
            >
              <Button variant="secondary" onClick={() => setAssessDialog(null)}>
                Cancel
              </Button>
              <Button onClick={handleSubmit} disabled={submitting}>
                {submitting ? "Submitting..." : "Submit Assessment"}
              </Button>
            </div>
          </div>
        </Dialog>
      )}
    </div>
  );
}
