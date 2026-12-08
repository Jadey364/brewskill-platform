import DateTime from '../../components/ui/DateTime.jsx'
import {
  Badge,
  Button,
  Card,
  EmptyState,
  Input,
  Select,
  Table,
} from "../../components/ui/index.js";
import ProgressChart from "./ProgressChart.jsx";
import RadarChart from "./RadarChart.jsx";
import { score, utcDate } from "./utils.js";
import "./analytics.css";

export function ProfileSummary({ profile }) {
  const items = [
    {
      label: "Overall competency",
      value: score(profile.overallScore),
      hint: `Target ${score(profile.targetScore)}`,
    },
    {
      label: "Assessed skills",
      value: String(profile.assessedSkillCount),
      hint: "Unassessed skills are excluded",
    },
    {
      label: "Skill gaps",
      value: String(profile.skillGapCount),
      hint: `Below ${score(profile.targetScore)}`,
    },
    {
      label: "Assessments",
      value: String(profile.assessmentCount),
      hint: <>Last assessed <DateTime value={profile.lastAssessedAt} timeZone="UTC" /></>,
    },
  ];
  return (
    <div className="uc06-summary metric-grid metric-grid--four">
      {items.map((item) => (
        <Card key={item.label} title={item.label} headingLevel={3}>
          <p className="uc06-metric">{item.value}</p>
          <p className="text-small text-muted">{item.hint}</p>
        </Card>
      ))}
    </div>
  );
}

export function ProfileFilters({
  draft,
  onDraftChange,
  onApply,
  onReset,
  programs,
  busy,
}) {
  const change = (key) => (event) =>
    onDraftChange({ ...draft, [key]: event.target.value });
  return (
    <Card
      title="Filters"
      description="Filter by assessment date (UTC) or by the required skills of one training program."
    >
      <form
        className="uc06-filters"
        onSubmit={(event) => {
          event.preventDefault();
          onApply();
        }}
      >
        <Input
          id="uc06-from"
          label="From"
          type="date"
          value={draft.from}
          onChange={change("from")}
          disabled={busy}
        />
        <Input
          id="uc06-to"
          label="To"
          type="date"
          value={draft.to}
          onChange={change("to")}
          disabled={busy}
        />
        <Select
          id="uc06-program"
          label="Training program"
          value={draft.programId}
          onChange={change("programId")}
          disabled={busy || programs.loading}
          hint={
            programs.error
              ? "Program options could not be loaded."
              : programs.truncated
                ? "Showing the first 100 authorized programs."
                : undefined
          }
        >
          <option value="">All programs</option>
          {programs.items.map((program) => (
            <option key={program.id} value={String(program.id)}>
              {program.name}
            </option>
          ))}
        </Select>
        <div className="uc06-filter-actions">
          <Button type="submit" loading={busy} disabled={busy}>
            Apply filters
          </Button>
          <Button
            type="button"
            variant="secondary"
            onClick={onReset}
            disabled={busy}
          >
            Reset
          </Button>
          {programs.error && (
            <Button type="button" variant="ghost" onClick={programs.retry}>
              Retry programs
            </Button>
          )}
        </div>
      </form>
    </Card>
  );
}

export function NoProfileData({ name }) {
  return (
    <EmptyState
      title="No assessment data available yet"
      description={
        name
          ? `No completed assessment for ${name} matches the current filters. Please complete practice submissions.`
          : "No completed assessment matches the current filters. Please complete practice submissions."
      }
    />
  );
}

export function ProfileBody({ profile }) {
  return (
    <>
      <Card
        title="Competency radar"
        description="Latest normalized score per assessed skill against the required threshold."
      >
        <RadarChart skills={profile.skills} target={profile.targetScore} />
      </Card>

      <Card
        title="Competency group scores"
        description="Equal-weight average of the assessed skills in each group."
      >
        <Table
          caption="Competency group scores"
          getRowKey={(row) => row.groupId}
          rows={profile.groups}
          emptyMessage="No assessed competency group."
          columns={[
            { key: "groupName", layout: 'text', header: "Competency group", rowHeader: true },
            {
              key: "score",
              layout: 'number', header: "Score",
              render: (row) => score(row.score),
            },
            { key: "assessedSkillCount", layout: 'number', header: "Assessed skills" },
          ]}
        />
      </Card>

      <Card
        title="Skill scores"
        description="One row per assessed skill; the latest completed assessment is used."
      >
        <Table
          caption="Latest skill scores"
          getRowKey={(row) => row.skillId}
          rows={profile.skills}
          emptyMessage="No assessed skill."
          columns={[
            { key: "skillName", layout: 'text', header: "Skill", rowHeader: true },
            { key: "groupName", layout: 'text', header: "Group" },
            {
              key: "score",
              layout: 'number', header: "Score",
              render: (row) => score(row.score),
            },
            {
              key: "target",
              layout: 'number', header: "Target",
              render: (row) => score(row.target),
            },
            {
              key: "status",
              layout: 'nowrap', header: "Status",
              render: (row) => (
                <Badge tone={row.gap ? "warning" : "success"}>
                  {row.gap ? "Needs practice" : "On track"}
                </Badge>
              ),
            },
            {
              key: "assessedAt",
              layout: 'date', header: "Assessed (UTC)",
              render: (row) => utcDate(row.assessedAt),
            },
          ]}
        />
      </Card>

      <Card
        title="Skill gaps"
        description="Skills below the required threshold, largest gap first."
      >
        {profile.gaps.length === 0 ? (
          <EmptyState
            title="No skill gap"
            description="Every assessed skill meets the required threshold."
          />
        ) : (
          <Table
            caption="Skill gaps"
            getRowKey={(row) => row.skillId}
            rows={profile.gaps}
            columns={[
              { key: "skillName", layout: 'text', header: "Skill", rowHeader: true },
              { key: "groupName", layout: 'text', header: "Group" },
              {
                key: "score",
                layout: 'number', header: "Score",
                render: (row) => score(row.score),
              },
              {
                key: "target",
                layout: 'number', header: "Target",
                render: (row) => score(row.target),
              },
              { key: "gap", layout: 'number', header: "Gap", render: (row) => score(row.gap) },
            ]}
          />
        )}
      </Card>

      <Card
        title="Progress history"
        description="Monthly average of every assessment completed in that UTC month."
      >
        <ProgressChart history={profile.history} target={profile.targetScore} />
        <Table
          caption="Monthly progress"
          getRowKey={(row) => row.period}
          rows={profile.history}
          emptyMessage="No assessment history."
          columns={[
            { key: "period", layout: 'nowrap', header: "Month (UTC)", rowHeader: true },
            {
              key: "score",
              layout: 'number', header: "Average score",
              render: (row) => score(row.score),
            },
            { key: "assessmentCount", layout: 'number', header: "Assessments" },
          ]}
        />
      </Card>
    </>
  );
}
