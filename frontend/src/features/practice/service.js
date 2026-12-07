import { ApiError } from '../../shared/api/httpClient.js'
export function createPracticeService(request) {
  const form = (skillId, notes, file, programId) => {
    const data = new FormData();
    if (programId !== undefined && programId !== null) data.append("programId", programId);
    if (skillId !== undefined && skillId !== null && skillId !== "")
      data.append("skillId", skillId);
    data.append("notes", notes ?? "");
    if (file) data.append("file", file);
    return data;
  };
  const list = async path => { const rows = await request(path, { cache: "no-store" }); if (!Array.isArray(rows)) throw new ApiError("The evidence list could not be loaded.", { code: "INVALID_RESPONSE" }); return rows; };
  return {
    submitEvidence: (programId, skillId, notes, file) =>
      request("/practice/evidence", {
        method: "POST",
        body: form(skillId, notes, file, programId),
      }),
    saveDraft: (programId, skillId, notes, file) =>
      request("/practice/drafts", {
        method: "POST",
        body: form(skillId, notes, file, programId),
      }),
    listDrafts: () => list("/practice/drafts"),
    updateDraft: (id, notes, file) =>
      request(`/practice/drafts/${id}`, {
        method: "PUT",
        body: form(null, notes, file),
      }),
    submitDraft: (id, programId) =>
      request(`/practice/drafts/${id}/submit?${new URLSearchParams({ programId })}`, { method: "POST" }),
    deleteDraft: (id) =>
      request(`/practice/drafts/${id}`, { method: "DELETE" }),
    listHistory: () => list("/practice/history"),
  };
}
