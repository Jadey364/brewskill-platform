export const analyticsFeature = {
  id: "analytics",
  title: "Competency Analytics",
  owner: "Trần Nguyễn Minh Cường · UC-06",
  pages: [
    {
      key: "analytics-overview",
      path: "analytics",
      title: "Competency Overview",
      kind: "analytics",
      description:
        "Your latest competency scores, skill gaps and progress history.",
    },
    {
      key: "analytics-people",
      path: "analytics/baristas",
      title: "Barista Progress",
      kind: "list",
    },
    {
      key: "analytics-barista",
      path: "analytics/baristas/:recordId",
      title: "Individual Competency Profile",
      kind: "analytics",
    },
  ],
};
