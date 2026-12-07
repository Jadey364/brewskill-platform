import { useLocation } from "react-router-dom";

/** Role is derived from the mounted workspace URL, never from a client-supplied claim. */
export function useWorkspaceRole() {
  const { pathname } = useLocation();
  const match = /^\/workspace\/([^/]+)(?:\/|$)/.exec(pathname);
  return match ? match[1] : null;
}

export function useAnalyticsPaths() {
  const role = useWorkspaceRole();
  const base = role ? `/workspace/${role}/analytics` : null;
  return {
    role,
    base,
    people: base ? `${base}/baristas` : null,
    profile: (id) => (base ? `${base}/baristas/${id}` : null),
  };
}
