import { useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import BackButton from "../../app/components/BackButton.jsx";
import {
  Alert,
  EmptyState,
  LoadingSpinner,
  PageHeader,
} from "../../components/ui/index.js";
import RecommendationsPanel from "../recommendation/RecommendationsPanel.jsx";
import { useRecommendationService } from "../recommendation/useRecommendationService.js";
import { useAnalyticsPaths } from "./analyticsNavigation.js";
import {
  NoProfileData,
  ProfileBody,
  ProfileFilters,
  ProfileSummary,
} from "./CompetencyProfilePanels.jsx";
import { useAnalyticsRead, useAnalyticsService } from "./useAnalyticsRead.js";
import { useProgramOptions } from "./useProgramOptions.js";

const EMPTY = { from: "", to: "", programId: "" };

export default function BaristaProfilePage() {
  const { recordId } = useParams();
  const analytics = useAnalyticsService();
  const recommendations = useRecommendationService();
  const paths = useAnalyticsPaths();
  const programs = useProgramOptions("scoped");
  const [applied, setApplied] = useState(EMPTY);
  const [draft, setDraft] = useState(EMPTY);
  const filters = useMemo(
    () => ({
      from: applied.from || undefined,
      to: applied.to || undefined,
      programId: applied.programId ? Number(applied.programId) : undefined,
    }),
    [applied],
  );
  const profile = useAnalyticsRead(analytics, "baristaProfile", [
    recordId,
    filters,
  ]);
  const actions = useAnalyticsRead(recommendations, "forBarista", [recordId]);
  const busy = profile.loading;
  const missingProgram = profile.error?.code === "PROGRAM_NOT_FOUND";
  const notFound = profile.error?.status === 404 && !missingProgram;
  const filtered = Object.values(applied).some(Boolean);

  return (
    <>
      <PageHeader
        title={profile.data?.baristaName ?? "Individual Competency Profile"}
        eyebrow="Competency Analytics"
        description="Latest competency scores, skill gaps and progress for one Barista inside your authorized training scope."
        actions={<BackButton to={paths.people} />}
      />
      {notFound ? (
        <EmptyState
          title="Competency profile not found"
          description="This Barista does not exist or is outside your authorized training scope."
        />
      ) : (
        <>
          <ProfileFilters
            draft={draft}
            onDraftChange={setDraft}
            onApply={() => setApplied(draft)}
            onReset={() => {
              setDraft(EMPTY);
              setApplied(EMPTY);
            }}
            programs={programs}
            busy={busy}
          />
          {profile.error ? (
            <Alert
              tone="error"
              title={
                missingProgram
                  ? "The selected training program is not available"
                  : "Competency profile could not be loaded"
              }
            >
              <p>{profile.error.message}</p>
              <button
                type="button"
                className="uc06-link"
                onClick={profile.retry}
              >
                Retry
              </button>
            </Alert>
          ) : profile.loading ? (
            <LoadingSpinner label="Loading competency profile" />
          ) : !profile.data.hasData ? (
            <NoProfileData name={profile.data.baristaName} />
          ) : (
            <>
              <ProfileSummary profile={profile.data} />
              <ProfileBody profile={profile.data} />
            </>
          )}
          <RecommendationsPanel state={actions} filtered={filtered} />
        </>
      )}
    </>
  );
}
