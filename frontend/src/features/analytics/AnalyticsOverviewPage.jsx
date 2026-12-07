import { useMemo, useState } from "react";
import {
  Alert,
  LoadingSpinner,
  PageHeader,
} from "../../components/ui/index.js";
import RecommendationsPanel from "../recommendation/RecommendationsPanel.jsx";
import { useRecommendationService } from "../recommendation/useRecommendationService.js";
import {
  NoProfileData,
  ProfileBody,
  ProfileFilters,
  ProfileSummary,
} from "./CompetencyProfilePanels.jsx";
import { useAnalyticsRead, useAnalyticsService } from "./useAnalyticsRead.js";
import { useProgramOptions } from "./useProgramOptions.js";

const EMPTY = { from: "", to: "", programId: "" };

export default function AnalyticsOverviewPage() {
  const analytics = useAnalyticsService();
  const recommendations = useRecommendationService();
  const programs = useProgramOptions("self");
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

  const profile = useAnalyticsRead(analytics, "myProfile", [filters]);
  const actions = useAnalyticsRead(recommendations, "mine", []);
  const busy = profile.loading;

  return (
    <>
      <PageHeader
        title="Competency Analytics"
        eyebrow="Barista"
        description="Your latest competency scores, skill gaps, progress and recommended training actions."
      />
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
        <Alert tone="error" title="Competency profile could not be loaded">
          <p>{profile.error.message}</p>
          <button type="button" className="uc06-link" onClick={profile.retry}>
            Retry
          </button>
        </Alert>
      ) : profile.loading ? (
        <LoadingSpinner label="Loading competency profile" />
      ) : !profile.data.hasData ? (
        <NoProfileData />
      ) : (
        <>
          <ProfileSummary profile={profile.data} />
          <ProfileBody profile={profile.data} />
        </>
      )}
      <RecommendationsPanel
        state={actions}
        filtered={applied !== EMPTY && Object.values(applied).some(Boolean)}
      />
    </>
  );
}
