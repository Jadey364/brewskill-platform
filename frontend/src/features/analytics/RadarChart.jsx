const RINGS = [20, 40, 60, 80, 100];

function point(cx, cy, radius, value, index, total) {
  const angle = -Math.PI / 2 + (index * 2 * Math.PI) / total;
  const distance = (radius * value) / 100;
  return [cx + distance * Math.cos(angle), cy + distance * Math.sin(angle)];
}
const polygon = (points) =>
  points.map(([x, y]) => `${x.toFixed(1)},${y.toFixed(1)}`).join(" ");
const short = (name) => (name.length > 16 ? `${name.slice(0, 15)}…` : name);

/** Dependency-free SVG radar. The accompanying skills/gaps table is the text alternative. */
export default function RadarChart({ skills, target }) {
  if (skills.length < 3)
    return (
      <p className="text-small text-muted">
        A radar chart needs at least three assessed skills; see the score table
        below.
      </p>
    );
  const size = 340,
    cx = size / 2,
    cy = size / 2,
    radius = 112,
    total = skills.length;
  const scorePoints = skills.map((skill, index) =>
    point(cx, cy, radius, skill.score, index, total),
  );
  const targetPoints = skills.map((_, index) =>
    point(cx, cy, radius, target, index, total),
  );
  return (
    <svg
      className="uc06-radar"
      viewBox={`0 0 ${size} ${size}`}
      role="img"
      aria-label={`Competency radar for ${total} assessed skills against a target of ${target}`}
    >
      {RINGS.map((ring) => (
        <polygon
          key={ring}
          className="uc06-radar-ring"
          points={polygon(
            skills.map((_, index) => point(cx, cy, radius, ring, index, total)),
          )}
        />
      ))}
      {skills.map((skill, index) => {
        const [x, y] = point(cx, cy, radius, 100, index, total);
        return (
          <line
            key={skill.skillId}
            className="uc06-radar-axis"
            x1={cx}
            y1={cy}
            x2={x}
            y2={y}
          />
        );
      })}
      <polygon className="uc06-radar-target" points={polygon(targetPoints)} />
      <polygon className="uc06-radar-score" points={polygon(scorePoints)} />
      {scorePoints.map(([x, y], index) => (
        <circle
          key={skills[index].skillId}
          className="uc06-radar-dot"
          cx={x}
          cy={y}
          r="3"
        />
      ))}
      {skills.map((skill, index) => {
        const [x, y] = point(cx, cy, radius + 20, 100, index, total);
        const anchor =
          Math.abs(x - cx) < 12 ? "middle" : x > cx ? "start" : "end";
        return (
          <text
            key={skill.skillId}
            className="uc06-radar-label"
            x={x}
            y={y}
            textAnchor={anchor}
            dominantBaseline="middle"
          >
            <title>{`${skill.skillName}: ${skill.score.toFixed(1)} / target ${skill.target.toFixed(1)}`}</title>
            {short(skill.skillName)}
          </text>
        );
      })}
    </svg>
  );
}
