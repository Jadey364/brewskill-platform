import { useMemo } from "react";
import { useAuth } from "../auth/useAuth.js";
import { createAnalyticsService } from "./service.js";

export { useServiceRead as useAnalyticsRead } from "../../shared/hooks/useServiceRead.js";

export function useAnalyticsService() {
  const { request } = useAuth();
  return useMemo(() => createAnalyticsService(request), [request]);
}
