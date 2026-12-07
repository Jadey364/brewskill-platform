const TICKS = [0, 20, 40, 60, 80, 100];
const WIDTH = 640;
const HEIGHT = 220;
const LEFT = 40;
const RIGHT = 16;
const TOP = 16;
const BOTTOM = 34;
const INNER_W = WIDTH - LEFT - RIGHT;
const INNER_H = HEIGHT - TOP - BOTTOM;

/** Dependency-free SVG progress chart. The month table below is the text alternative. */
export default function ProgressChart({ history, target }) {
  if (!history.length)
    return (
      <p className="text-small text-muted">
        No assessment history in the selected period.
      </p>
    );

  const x = (index) =>
    history.length === 1
      ? LEFT + INNER_W / 2
      : LEFT + (index * INNER_W) / (history.length - 1);
  const y = (value) =>
    TOP + INNER_H - (Math.max(0, Math.min(100, value)) / 100) * INNER_H;
  const line = history
    .map(
      (point, index) => `${x(index).toFixed(1)},${y(point.score).toFixed(1)}`,
    )
    .join(" ");
  const step = Math.max(1, Math.ceil(history.length / 6));

  return (
    <div
      className="uc06-chart-scroll"
      tabIndex={0}
      role="region"
      aria-label="Monthly progress chart"
    >
      <svg
        className="uc06-progress"
        viewBox={`0 0 ${WIDTH} ${HEIGHT}`}
        role="img"
        aria-label={`Monthly average competency for ${history.length} months against a target of ${target}`}
      >
        {TICKS.map((tick) => (
          <g key={tick}>
            <line
              className="uc06-progress-grid"
              x1={LEFT}
              y1={y(tick)}
              x2={WIDTH - RIGHT}
              y2={y(tick)}
            />
            <text
              className="uc06-progress-tick"
              x={LEFT - 8}
              y={y(tick)}
              textAnchor="end"
              dominantBaseline="middle"
            >
              {tick}
            </text>
          </g>
        ))}
        <line
          className="uc06-progress-target"
          x1={LEFT}
          y1={y(target)}
          x2={WIDTH - RIGHT}
          y2={y(target)}
        />
        {history.length > 1 && (
          <polyline className="uc06-progress-line" points={line} />
        )}
        {history.map((point, index) => (
          <circle
            key={point.period}
            className="uc06-progress-dot"
            cx={x(index)}
            cy={y(point.score)}
            r="3.5"
          >
            <title>{`${point.period}: ${point.score.toFixed(1)} across ${point.assessmentCount} assessments`}</title>
          </circle>
        ))}
        {history.map((point, index) =>
          index % step === 0 || index === history.length - 1 ? (
            <text
              key={point.period}
              className="uc06-progress-label"
              x={x(index)}
              y={HEIGHT - 12}
              textAnchor="middle"
            >
              {point.period}
            </text>
          ) : null,
        )}
      </svg>
    </div>
  );
}
