import { useMemo } from "react";
import { useAuth } from "../auth/useAuth.js";
import { createRecommendationService } from "./service.js";

export function useRecommendationService() {
  const { request } = useAuth();
  return useMemo(() => createRecommendationService(request), [request]);
}
