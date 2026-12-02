export function createPracticeService(request) {
  const json = (method, body) => ({ method, headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  return {
    submitEvidence: (input) => request("/practice/submit", json("POST", input)),
    listPending: () => request("/practice/pending", { cache: "no-store" }),
    getPending: (id) => request(`/practice/pending/${id}`, { cache: "no-store" }),
  };
}