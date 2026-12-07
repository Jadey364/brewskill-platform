import { ApiError } from "../../shared/api/httpClient.js";

function invalid() {
  return new ApiError("The server returned an invalid analytics response.", {
    code: "INVALID_RESPONSE",
  });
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
function count(value) {
  if (!Number.isSafeInteger(value) || value < 0) throw invalid();
  return value;
}
function number(value) {
  if (typeof value !== "number" || !Number.isFinite(value)) throw invalid();
  return value;
}
function nullableNumber(value) {
  return value == null ? null : number(value);
}
function instant(value) {
  if (value == null) return null;
  if (typeof value !== "string" || !Number.isFinite(Date.parse(value)))
    throw invalid();
  return value;
}

export function profileId(value) {
  if (typeof value === "string" && !/^[0-9]+$/.test(value)) throw invalid();
  return safeId(typeof value === "string" ? Number(value) : value);
}

function filterParams(filters = {}) {
  const params = new URLSearchParams();
  if (filters.from) params.set("from", filters.from);
  if (filters.to) params.set("to", filters.to);
  if (filters.programId) params.set("programId", String(filters.programId));
  return params.toString();
}

function group(value) {
  if (!value) throw invalid();
  return {
    groupId: safeId(value.groupId),
    groupName: text(value.groupName),
    score: number(value.score),
    assessedSkillCount: count(value.assessedSkillCount),
  };
}
function skill(value) {
  if (!value) throw invalid();
  return {
    skillId: safeId(value.skillId),
    groupId: safeId(value.groupId),
    groupName: text(value.groupName),
    skillName: text(value.skillName),
    score: number(value.score),
    target: number(value.target),
    gap: flag(value.gap),
    assessedAt: instant(value.assessedAt),
  };
}
function gapRow(value) {
  if (!value) throw invalid();
  return {
    skillId: safeId(value.skillId),
    groupId: safeId(value.groupId),
    groupName: text(value.groupName),
    skillName: text(value.skillName),
    score: number(value.score),
    target: number(value.target),
    gap: number(value.gap),
  };
}
function point(value) {
  if (!value || !/^[0-9]{4}-[0-9]{2}$/.test(text(value.period)))
    throw invalid();
  return {
    period: value.period,
    score: number(value.score),
    assessmentCount: count(value.assessmentCount),
  };
}

function profile(value) {
  if (
    !value ||
    !Array.isArray(value.groups) ||
    !Array.isArray(value.skills) ||
    !Array.isArray(value.gaps) ||
    !Array.isArray(value.history)
  )
    throw invalid();
  const result = {
    baristaId: safeId(value.baristaId),
    baristaName: text(value.baristaName),
    hasData: flag(value.hasData),
    overallScore: nullableNumber(value.overallScore),
    targetScore: number(value.targetScore),
    assessedSkillCount: count(value.assessedSkillCount),
    skillGapCount: count(value.skillGapCount),
    assessmentCount: count(value.assessmentCount),
    lastAssessedAt: instant(value.lastAssessedAt),
    groups: value.groups.map(group),
    skills: value.skills.map(skill),
    gaps: value.gaps.map(gapRow),
    history: value.history.map(point),
  };
  if (result.hasData === (result.overallScore == null)) throw invalid();
  return result;
}

function row(value) {
  if (
    !value ||
    !["NO_DATA", "ON_TRACK", "NEEDS_PRACTICE"].includes(value.status)
  )
    throw invalid();
  return {
    userId: safeId(value.userId),
    fullName: text(value.fullName),
    email: value.email == null ? null : text(value.email),
    overallScore: nullableNumber(value.overallScore),
    assessedSkillCount: count(value.assessedSkillCount),
    skillGapCount: count(value.skillGapCount),
    assessmentCount: count(value.assessmentCount),
    lastAssessedAt: instant(value.lastAssessedAt),
    status: value.status,
  };
}

function page(value) {
  if (!value || !Array.isArray(value.items)) throw invalid();
  for (const key of ["page", "size", "totalElements", "totalPages"])
    if (!Number.isSafeInteger(value[key]) || value[key] < 0) throw invalid();
  if (
    value.size < 1 ||
    value.size > 100 ||
    value.totalPages !== Math.ceil(value.totalElements / value.size) ||
    value.items.length > value.size
  )
    throw invalid();
  return { ...value, items: value.items.map(row) };
}

function overviewData(value) {
  if (!value) throw invalid();
  return {
    baristaCount: count(value.baristaCount),
    assessedBaristaCount: count(value.assessedBaristaCount),
    averageScore: nullableNumber(value.averageScore),
    skillGapCount: count(value.skillGapCount),
    targetScore: number(value.targetScore),
  };
}

export function createAnalyticsService(request) {
  return {
    myProfile: async (filters) =>
      profile(
        await request(`/analytics/my-profile?${filterParams(filters)}`, {
          cache: "no-store",
        }),
      ),
    baristas: async (query) =>
      page(
        await request(`/analytics/baristas?${new URLSearchParams(query)}`, {
          cache: "no-store",
        }),
      ),
    baristaProfile: async (id, filters) =>
      profile(
        await request(
          `/analytics/baristas/${profileId(id)}?${filterParams(filters)}`,
          { cache: "no-store" },
        ),
      ),
    overview: async () =>
      overviewData(await request("/analytics/overview", { cache: "no-store" })),
  };
}
