import { Navigate } from "react-router-dom";
import AccessDenied from "../auth/AccessDenied.jsx";
import { useWorkspaceRole } from "../analytics/analyticsNavigation.js";

export default function RecommendationsEntryPage() {
  const role = useWorkspaceRole();
  if (role === "barista")
    return <Navigate to="/workspace/barista/analytics" replace />;
  if (role === "trainer" || role === "manager")
    return <Navigate to={`/workspace/${role}/analytics/baristas`} replace />;
  return <AccessDenied />;
}
