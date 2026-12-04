import { useEffect, useMemo, useRef, useState } from "react";
import {
  Alert,
  Badge,
  Button,
  Card,
  Dialog,
  EmptyState,
  Input,
  LoadingSpinner,
  PageHeader,
  Select,
  Tabs,
  Textarea,
} from "../../components/ui/index.js";
import { useAuth } from "../auth/useAuth.js";
import { createPracticeService } from "./service.js";
import EvidenceMedia from "./EvidenceMedia.jsx";

const MAX_BYTES = 50 * 1024 * 1024;
const ALLOWED = ["image/jpeg", "video/mp4"];
const LIMIT_MESSAGE =
  "Invalid file type or file size exceeds the allowed limit.";

export default function PracticePage() {
  const { request } = useAuth();
  const service = useMemo(() => createPracticeService(request), [request]);
  const fileRef = useRef(null);
  const cancelDeleteRef = useRef(null);
  const [tab, setTab] = useState("new");
  const [skills, setSkills] = useState([]);
  const [loadingSkills, setLoadingSkills] = useState(true);
  const [form, setForm] = useState({ skillId: "", notes: "" });
  const [editingDraft, setEditingDraft] = useState(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [draftsState, setDraftsState] = useState({ key: null, data: [], error: "" });
  const [historyState, setHistoryState] = useState({ key: null, data: [], error: "" });
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [viewTarget, setViewTarget] = useState(null);
  const [refreshKey, setRefreshKey] = useState(0);
  const draftsKey = tab === "drafts" ? `d-${refreshKey}` : null;
  const historyKey = tab === "history" ? `h-${refreshKey}` : null;

  useEffect(() => {
    let cancelled = false;
    async function loadSkills() {
      setLoadingSkills(true);
      try {
        const data = await request("/competency/skills");
        const list = Array.isArray(data) ? data : [];
        if (!cancelled) setSkills(list);
      } catch (err) {
        if (!cancelled)
          setError(err.message || "Failed to load competency skills.");
      } finally {
        if (!cancelled) setLoadingSkills(false);
      }
    }
    loadSkills();
    return () => {
      cancelled = true;
    };
  }, [request]);

  useEffect(() => {
    if (!draftsKey) return undefined;
    let active = true;
    service
      .listDrafts()
      .then((data) => {
        if (active) setDraftsState({ key: draftsKey, data, error: "" });
      })
      .catch((err) => {
        if (active) setDraftsState({ key: draftsKey, data: [], error: err.message });
      });
    return () => {
      active = false;
    };
  }, [draftsKey, service]);

  useEffect(() => {
    if (!historyKey) return undefined;
    let active = true;
    service
      .listHistory()
      .then((data) => {
        if (active) setHistoryState({ key: historyKey, data, error: "" });
      })
      .catch((err) => {
        if (active) setHistoryState({ key: historyKey, data: [], error: err.message });
      });
    return () => {
      active = false;
    };
  }, [historyKey, service]);

  const draftsLoading = draftsKey !== null && draftsState.key !== draftsKey;
  const historyLoading = historyKey !== null && historyState.key !== historyKey;

  const skillOptions = [
    { value: "", label: "Select a skill..." },
    ...skills.map((skill) => ({ value: String(skill.id), label: skill.name })),
  ];

  function resetForm() {
    setForm({ skillId: "", notes: "" });
    setEditingDraft(null);
    if (fileRef.current) fileRef.current.value = "";
  }

  function validate(file, requireFile) {
    if (!editingDraft && !form.skillId)
      return "Please select a competency skill.";
    if (requireFile && !file) return "Please select a file to upload.";
    if (file && (!ALLOWED.includes(file.type) || file.size > MAX_BYTES))
      return LIMIT_MESSAGE;
    return "";
  }

  async function handleSubmit(asDraft) {
    const file = fileRef.current?.files?.[0] ?? null;
    const problem = validate(file, !editingDraft);
    if (problem) {
      setError(problem);
      return;
    }
    setBusy(true);
    setError("");
    setNotice("");
    try {
      if (editingDraft) {
        await service.updateDraft(editingDraft.id, form.notes, file);
        setNotice("Draft updated.");
      } else if (asDraft) {
        await service.saveDraft(Number(form.skillId), form.notes, file);
        setNotice("Draft saved. Submit it when you are ready.");
      } else {
        await service.submitEvidence(Number(form.skillId), form.notes, file);
        setNotice("Evidence submitted successfully.");
      }
      resetForm();
      setRefreshKey((key) => key + 1);
    } catch (err) {
      setError(err.message || "Failed to save practice evidence.");
    } finally {
      setBusy(false);
    }
  }

  function startEdit(draft) {
    setEditingDraft(draft);
    setForm({ skillId: String(draft.skillId), notes: draft.notes ?? "" });
    if (fileRef.current) fileRef.current.value = "";
    setTab("new");
    setError("");
    setNotice("");
  }

  async function submitDraft(draft) {
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await service.submitDraft(draft.id);
      setNotice("Evidence submitted successfully.");
      setRefreshKey((key) => key + 1);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function confirmDelete() {
    if (!deleteTarget) return;
    setBusy(true);
    try {
      await service.deleteDraft(deleteTarget.id);
      setNotice("Draft deleted.");
      setDeleteTarget(null);
      setRefreshKey((key) => key + 1);
    } catch (err) {
      setError(err.message);
      setDeleteTarget(null);
    } finally {
      setBusy(false);
    }
  }

  const newTab = (
    <Card
      title={editingDraft ? "Edit Draft" : "New Submission"}
      headingLevel={2}
    >
      <form
        className="stack"
        onSubmit={(event) => {
          event.preventDefault();
          handleSubmit(false);
        }}
      >
        {editingDraft && (
          <Alert tone="info">
            Editing draft for {editingDraft.skillName}. Choosing a new file
            replaces the old one.
          </Alert>
        )}
        <Select
          label="Competency Skill"
          required
          value={form.skillId}
          options={skillOptions}
          disabled={loadingSkills || Boolean(editingDraft)}
          onChange={(event) =>
            setForm({ ...form, skillId: event.target.value })
          }
          hint={
            loadingSkills
              ? "Loading available skills..."
              : skills.length === 0
                ? "No competency skills are currently available."
                : "Select the skill you are submitting evidence for."
          }
        />
        <Input
          ref={fileRef}
          label="Image or video evidence"
          type="file"
          accept="image/jpeg,video/mp4"
          required={!editingDraft}
          hint="JPG image or MP4 video, up to 50 MB."
        />
        <Textarea
          label="Notes"
          value={form.notes}
          onChange={(event) => setForm({ ...form, notes: event.target.value })}
          placeholder="Optional notes for the trainer..."
        />
        <div className="row" style={{ gap: "0.5rem", flexWrap: "wrap" }}>
          <Button type="submit" disabled={busy || loadingSkills}>
            {busy
              ? "Saving..."
              : editingDraft
                ? "Save Changes"
                : "Submit Evidence"}
          </Button>
          {!editingDraft && (
            <Button
              type="button"
              variant="secondary"
              disabled={busy || loadingSkills}
              onClick={() => handleSubmit(true)}
            >
              Save Draft
            </Button>
          )}
          {editingDraft && (
            <Button
              type="button"
              variant="secondary"
              disabled={busy}
              onClick={resetForm}
            >
              Cancel Edit
            </Button>
          )}
        </div>
      </form>
    </Card>
  );

  const draftsTab = (
    <Card title="Saved Drafts" headingLevel={2}>
      {draftsLoading && <LoadingSpinner label="Loading drafts" />}
      {draftsState.error && <Alert tone="error">{draftsState.error}</Alert>}
      {!draftsLoading && !draftsState.error && draftsState.data.length === 0 && (
        <EmptyState
          title="No drafts"
          description="Save a submission as a draft to continue later."
        />
      )}
      {draftsState.data.length > 0 && (
        <table className="table">
          <thead>
            <tr>
              <th>Skill</th>
              <th>File</th>
              <th>Updated</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {draftsState.data.map((draft) => (
              <tr key={draft.id}>
                <td>{draft.skillName}</td>
                <td>
                  {draft.mediaType === "video/mp4" ? "MP4 video" : "JPG image"}
                </td>
                <td>{new Date(draft.updatedDate).toLocaleString()}</td>
                <td>
                  <div
                    className="row"
                    style={{ gap: "0.5rem", flexWrap: "wrap" }}
                  >
                    <Button disabled={busy} onClick={() => submitDraft(draft)}>
                      Submit
                    </Button>
                    <Button
                      variant="secondary"
                      disabled={busy}
                      onClick={() => startEdit(draft)}
                    >
                      Edit
                    </Button>
                    <Button
                      variant="danger"
                      disabled={busy}
                      onClick={() => setDeleteTarget(draft)}
                    >
                      Delete
                    </Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </Card>
  );

  const historyTab = (
    <Card title="Submission History" headingLevel={2}>
      {historyLoading && <LoadingSpinner label="Loading submission history" />}
      {historyState.error && <Alert tone="error">{historyState.error}</Alert>}
      {!historyLoading && !historyState.error && historyState.data.length === 0 && (
        <EmptyState
          title="No submissions yet"
          description="Submitted evidence appears here."
        />
      )}
      {historyState.data.length > 0 && (
        <table className="table">
          <thead>
            <tr>
              <th>Skill</th>
              <th>File</th>
              <th>Submitted</th>
              <th>Status</th>
              <th>Media</th>
            </tr>
          </thead>
          <tbody>
            {historyState.data.map((item) => (
              <tr key={item.id}>
                <td>{item.skillName}</td>
                <td>
                  {item.mediaType === "video/mp4"
                    ? "MP4 video"
                    : item.mediaType === "image/jpeg"
                      ? "JPG image"
                      : "External link"}
                </td>
                <td>
                  {item.submissionDate
                    ? new Date(item.submissionDate).toLocaleString()
                    : "—"}
                </td>
                <td>
                  <Badge
                    tone={item.status === "ASSESSED" ? "success" : "warning"}
                  >
                    {item.status}
                  </Badge>
                </td>
                <td>
                  <Button
                    variant="secondary"
                    onClick={() => setViewTarget(item)}
                  >
                    View
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </Card>
  );

  return (
    <div className="stack stack-lg">
      <PageHeader
        title="Submit Practice Evidence"
        description="Upload JPG or MP4 practice evidence for trainer assessment."
      />
      {notice && (
        <Alert tone="success" onDismiss={() => setNotice("")}>
          {notice}
        </Alert>
      )}
      {error && (
        <Alert tone="error" onDismiss={() => setError("")}>
          {error}
        </Alert>
      )}
      <Tabs
        label="Practice evidence"
        value={tab}
        onValueChange={setTab}
        items={[
          {
            value: "new",
            label: editingDraft ? "Edit Draft" : "New Submission",
            content: newTab,
          },
          { value: "drafts", label: "Drafts", content: draftsTab },
          { value: "history", label: "History", content: historyTab },
        ]}
      />
      <Dialog
        open={Boolean(deleteTarget)}
        onClose={() => setDeleteTarget(null)}
        title="Delete Draft?"
        initialFocusRef={cancelDeleteRef}
        description="The draft and its uploaded file will be permanently removed."
      >
        <div
          className="row"
          style={{ justifyContent: "flex-end", gap: "0.5rem" }}
        >
          <Button
            ref={cancelDeleteRef}
            variant="secondary"
            onClick={() => setDeleteTarget(null)}
          >
            Cancel
          </Button>
          <Button variant="danger" disabled={busy} onClick={confirmDelete}>
            {busy ? "Deleting..." : "Delete Draft"}
          </Button>
        </div>
      </Dialog>
      <Dialog
        open={Boolean(viewTarget)}
        onClose={() => setViewTarget(null)}
        title={viewTarget ? `Evidence — ${viewTarget.skillName}` : "Evidence"}
      >
        {viewTarget && <EvidenceMedia evidence={viewTarget} />}
      </Dialog>
    </div>
  );
}
