import {
  Alert,
  Badge,
  Card,
  EmptyState,
  LoadingSpinner,
} from "../../components/ui/index.js";
import "../analytics/analytics.css";

const TONES = { HIGH: "error", MEDIUM: "warning", LOW: "neutral" };
const LABELS = {
  HIGH: "High priority",
  MEDIUM: "Medium priority",
  LOW: "Low priority",
};

export default function RecommendationsPanel({ state, filtered }) {
  return (
    <Card
      title="Recommended training actions"
      description="Gap-based suggestions computed from the latest completed assessment per skill."
    >
      {state.error ? (
        <Alert tone="error" title="Recommendations could not be loaded">
          <p>{state.error.message}</p>
          <button type="button" className="uc06-link" onClick={state.retry}>
            Retry
          </button>
        </Alert>
      ) : state.loading ? (
        <LoadingSpinner label="Loading recommendations" />
      ) : !state.data.hasData ? (
        <EmptyState
          title="No assessment data available yet"
          description="Complete practice submissions and trainer assessments to receive training recommendations."
        />
      ) : state.data.items.length === 0 ? (
        <EmptyState
          title="No recommended action"
          description="Every assessed skill meets the required threshold. Keep practicing to maintain competency."
        />
      ) : (
        <>
          {filtered && (
            <Alert tone="info">
              Recommendations always use the latest completed assessments and
              ignore the date/program filters above.
            </Alert>
          )}
          <ul className="uc06-rec-list">
            {state.data.items.map((item) => (
              <li key={item.skillId} className="uc06-rec-item">
                <div className="uc06-rec-head">
                  <p className="uc06-rec-title">
                    {item.skillName}
                    <span className="text-small text-muted">
                      {" "}
                      · {item.groupName}
                    </span>
                  </p>
                  <Badge tone={TONES[item.priority]}>
                    {LABELS[item.priority]}
                  </Badge>
                </div>
                <p className="uc06-rec-text">
                  Score {item.currentScore.toFixed(1)} / target{" "}
                  {item.targetScore.toFixed(1)} · gap {item.gap.toFixed(1)}
                </p>
                <p className="uc06-rec-text">{item.reason}</p>
                <p className="uc06-rec-text">{item.suggestedAction}</p>
              </li>
            ))}
          </ul>
        </>
      )}
    </Card>
  );
}
