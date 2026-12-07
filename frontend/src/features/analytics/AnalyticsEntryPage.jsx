import { Navigate } from "react-router-dom";
import AccessDenied from "../auth/AccessDenied.jsx";
import AnalyticsOverviewPage from "./AnalyticsOverviewPage.jsx";
import BaristaProfilePage from "./BaristaProfilePage.jsx";
import BaristaProgressPage from "./BaristaProgressPage.jsx";
import { useWorkspaceRole } from "./analyticsNavigation.js";

/**
 * Feature-owned dispatch. The workspace guard already guarantees the URL role
 * equals the confirmed single role; the server independently re-authorizes
 * every analytics request, so this dispatch is presentation only.
 */
export default function AnalyticsEntryPage({ pageKey }) {
  const role = useWorkspaceRole();
  if (role === "barista") {
    if (pageKey === "analytics-overview") return <AnalyticsOverviewPage />;
    return <Navigate to="/workspace/barista/analytics" replace />;
  }
  if (role === "trainer" || role === "manager") {
    if (pageKey === "analytics-overview")
      return <Navigate to={`/workspace/${role}/analytics/baristas`} replace />;
    if (pageKey === "analytics-barista") return <BaristaProfilePage />;
    return <BaristaProgressPage />;
  }
  return <AccessDenied />;
}
