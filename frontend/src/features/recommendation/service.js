import { ApiError } from "../../shared/api/httpClient.js";

function invalid() {
  return new ApiError(
    "The server returned an invalid recommendation response.",
    {
      code: "INVALID_RESPONSE",
    },
  );
}

function safeId(value) {
  if (!Number.isSafeInteger(value) || value <= 0) throw invalid();
  return value;
}

function text(value) {
  if (typeof value !== "string") throw invalid();
  return value;
}

function flag(value) {
  if (typeof value !== "boolean") throw invalid();
  return value;
}

function number(value) {
  if (typeof value !== "number" || !Number.isFinite(value)) throw invalid();
  return value;
}

export function recommendationId(value) {
  if (typeof value === "string" && !/^[0-9]+$/.test(value)) throw invalid();
  return safeId(typeof value === "string" ? Number(value) : value);
}

function item(value) {
  if (!value || !["HIGH", "MEDIUM", "LOW"].includes(value.priority))
    throw invalid();
  return {
    skillId: safeId(value.skillId),
    groupId: safeId(value.groupId),
    skillName: text(value.skillName),
    groupName: text(value.groupName),
    currentScore: number(value.currentScore),
    targetScore: number(value.targetScore),
    gap: number(value.gap),
    priority: value.priority,
    reason: text(value.reason),
    suggestedAction: text(value.suggestedAction),
  };
}

function list(value) {
  if (!value || !Array.isArray(value.items)) throw invalid();
  const result = {
    baristaId: safeId(value.baristaId),
    baristaName: text(value.baristaName),
    hasData: flag(value.hasData),
    targetScore: number(value.targetScore),
    items: value.items.map(item),
  };
  if (!result.hasData && result.items.length > 0) throw invalid();
  return result;
}

export function createRecommendationService(request) {
  return {
    mine: async () =>
      list(
        await request("/recommendations/my-recommendations", {
          cache: "no-store",
        }),
      ),
    forBarista: async (id) =>
      list(
        await request(`/recommendations/baristas/${recommendationId(id)}`, {
          cache: "no-store",
        }),
      ),
  };
}
