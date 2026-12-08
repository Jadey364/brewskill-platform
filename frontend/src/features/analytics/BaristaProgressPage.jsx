import TruncatedText from '../../components/ui/TruncatedText.jsx'
import { useState } from "react";
import {
  Alert,
  Badge,
  Button,
  Card,
  EmptyState,
  Input,
  LoadingSpinner,
  PageHeader,
  Table,
} from "../../components/ui/index.js";
import { score, utcDate } from "./utils.js";
import { useAnalyticsPaths } from "./analyticsNavigation.js";
import { useAnalyticsRead, useAnalyticsService } from "./useAnalyticsRead.js";
import "./analytics.css";

const SIZE = 20;
const TONES = {
  NO_DATA: "neutral",
  ON_TRACK: "success",
  NEEDS_PRACTICE: "warning",
};
const LABELS = {
  NO_DATA: "No data",
  ON_TRACK: "On track",
  NEEDS_PRACTICE: "Needs practice",
};

export default function BaristaProgressPage() {
  const service = useAnalyticsService();
  const paths = useAnalyticsPaths();
  const [applied, setApplied] = useState({ search: "", page: 0 });
  const [draft, setDraft] = useState("");

  const rows = useAnalyticsRead(service, "baristas", [
    { page: String(applied.page), size: String(SIZE), search: applied.search },
  ]);
  const overview = useAnalyticsRead(service, "overview", []);

  const page = rows.data;
  const lastPage = page ? Math.max(0, page.totalPages - 1) : 0;

  return (
    <>
      <PageHeader
        title="Barista Progress"
        eyebrow="Competency Analytics"
        description="Competency outcomes for the Baristas inside your authorized training scope."
      />

      {overview.error ? (
        <Alert tone="error" title="Overview could not be loaded">
          <button type="button" className="uc06-link" onClick={overview.retry}>
            Retry overview
          </button>
        </Alert>
      ) : overview.loading ? (
        <LoadingSpinner label="Loading store overview" />
      ) : (
        <div className="uc06-summary metric-grid metric-grid--four">
          <Card title="Baristas in scope" headingLevel={3}>
            <p className="uc06-metric">{overview.data.baristaCount}</p>
          </Card>
          <Card title="Assessed Baristas" headingLevel={3}>
            <p className="uc06-metric">{overview.data.assessedBaristaCount}</p>
          </Card>
          <Card title="Average competency" headingLevel={3}>
            <p className="uc06-metric">{score(overview.data.averageScore)}</p>
            <p className="text-small text-muted">
              Target {score(overview.data.targetScore)}
            </p>
          </Card>
          <Card title="Open skill gaps" headingLevel={3}>
            <p className="uc06-metric">{overview.data.skillGapCount}</p>
          </Card>
        </div>
      )}

      <Card
        title="All Baristas"
        description="Search by name or email. Results stay inside your scope."
      >
        <form
          className="uc06-search"
          onSubmit={(event) => {
            event.preventDefault();
            setApplied({ search: draft, page: 0 });
          }}
        >
          <Input
            id="uc06-search"
            label="Search"
            value={draft}
            onChange={(event) => setDraft(event.target.value)}
            maxLength={254}
          />
          <div className="uc06-filter-actions">
            <Button type="submit" disabled={rows.loading}>
              Apply
            </Button>
            <Button
              type="button"
              variant="secondary"
              disabled={rows.loading}
              onClick={() => {
                setDraft("");
                setApplied({ search: "", page: 0 });
              }}
            >
              Reset
            </Button>
          </div>
        </form>

        {rows.error ? (
          <Alert tone="error" title="Barista progress could not be loaded">
            <p>{rows.error.message}</p>
            <button type="button" className="uc06-link" onClick={rows.retry}>
              Retry
            </button>
          </Alert>
        ) : rows.loading ? (
          <LoadingSpinner label="Loading Barista progress" />
        ) : page.items.length === 0 ? (
          <EmptyState
            title={
              applied.search ? "No matching Barista" : "No Barista in scope"
            }
            description={
              applied.search
                ? "No Barista in your scope matches this search."
                : "Assign Baristas to an active training program to see their competency progress."
            }
          />
        ) : (
          <>
            <Table
              caption="Barista competency progress"
              getRowKey={(row) => row.userId}
              rows={page.items}
              columns={[
                {
                  key: "fullName",
                  layout: 'identity', header: "Barista",
                  rowHeader: true,
                  render: (row) => (
                    <span className="uc06-person">
                      <span>{row.fullName}</span>
                      <TruncatedText className="text-small text-muted" value={row.email || "No email"} />
                    </span>
                  ),
                },
                {
                  key: "overallScore",
                  layout: 'number', header: "Overall",
                  render: (row) => score(row.overallScore),
                },
                { key: "assessedSkillCount", layout: 'number', header: "Assessed skills" },
                { key: "skillGapCount", layout: 'number', header: "Gaps" },
                { key: "assessmentCount", layout: 'number', header: "Assessments" },
                {
                  key: "lastAssessedAt",
                  layout: 'date', header: "Last assessed (UTC)",
                  render: (row) => utcDate(row.lastAssessedAt),
                },
                {
                  key: "status",
                  layout: 'nowrap', header: "Status",
                  render: (row) => (
                    <Badge tone={TONES[row.status]}>{LABELS[row.status]}</Badge>
                  ),
                },
                {
                  key: "action",
                  layout: 'actions', header: "Action",
                  render: (row) => (
                    <Button variant="ghost" to={paths.profile(row.userId)}>
                      View profile
                    </Button>
                  ),
                },
              ]}
            />
            <div className="uc06-paging">
              <Button
                variant="secondary"
                disabled={applied.page === 0 || rows.loading}
                onClick={() =>
                  setApplied((value) => ({ ...value, page: value.page - 1 }))
                }
              >
                Previous
              </Button>
              <span className="text-small text-muted">
                Page {page.page + 1} of {Math.max(1, page.totalPages)} ·{" "}
                {page.totalElements} Baristas
              </span>
              <Button
                variant="secondary"
                disabled={applied.page >= lastPage || rows.loading}
                onClick={() =>
                  setApplied((value) => ({ ...value, page: value.page + 1 }))
                }
              >
                Next
              </Button>
            </div>
          </>
        )}
      </Card>
    </>
  );
}
