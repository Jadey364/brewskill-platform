export function createCertificationService(request) {
  const json = (method, body) => ({
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });

  return {
    listEligible: () =>
      request("/certificates/eligible", { cache: "no-store" }),
    listCertificates: () => request("/certificates", { cache: "no-store" }),
    issueCertificate: (baristaId, comments) =>
      request("/certificates/issue", json("POST", { baristaId, comments })),
  };
}
