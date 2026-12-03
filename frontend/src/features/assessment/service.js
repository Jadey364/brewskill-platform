export function createAssessmentService(request) {
  const json = (method, body) => ({ method, headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  return {
    listPending: () => request("/practice/pending", { cache: "no-store" }),
    getPending: (id) => request(`/practice/pending/${id}`, { cache: "no-store" }),
    submitAssessment: (input) => request("/assessments/submit", json("POST", input)),
  };
}