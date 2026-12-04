export function createPracticeService(request) {
  const form = (skillId, notes, file) => {
    const data = new FormData();
    if (skillId !== undefined && skillId !== null && skillId !== "")
      data.append("skillId", skillId);
    data.append("notes", notes ?? "");
    if (file) data.append("file", file);
    return data;
  };
  return {
    submitEvidence: (skillId, notes, file) =>
      request("/practice/evidence", {
        method: "POST",
        body: form(skillId, notes, file),
      }),
    saveDraft: (skillId, notes, file) =>
      request("/practice/drafts", {
        method: "POST",
        body: form(skillId, notes, file),
      }),
    listDrafts: () => request("/practice/drafts", { cache: "no-store" }),
    updateDraft: (id, notes, file) =>
      request(`/practice/drafts/${id}`, {
        method: "PUT",
        body: form(null, notes, file),
      }),
    submitDraft: (id) =>
      request(`/practice/drafts/${id}/submit`, { method: "POST" }),
    deleteDraft: (id) =>
      request(`/practice/drafts/${id}`, { method: "DELETE" }),
    listHistory: () => request("/practice/history", { cache: "no-store" }),
  };
}
