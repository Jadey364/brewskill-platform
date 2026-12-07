import { useEffect, useMemo, useState } from "react";
import { useAuth } from "../auth/useAuth.js";
import { createAnalyticsService } from "./service.js";

export function useAnalyticsService() {
  const { request } = useAuth();
  return useMemo(() => createAnalyticsService(request), [request]);
}

/** Keyed read state: stale responses never replace newer results; explicit retry. */
export function useAnalyticsRead(service, method, args) {
  const input = JSON.stringify(args);
  const [revision, setRevision] = useState(0);
  const [result, setResult] = useState(null);
  const key = JSON.stringify([method, input, revision]);
  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => service[method](...JSON.parse(input)))
      .then((data) => {
        if (active) setResult({ key, data });
      })
      .catch((error) => {
        if (active) setResult({ key, error });
      });
    return () => {
      active = false;
    };
  }, [service, method, input, key]);
  const current = result?.key === key ? result : null;
  return {
    data: current?.data,
    error: current?.error,
    loading: !current,
    retry: () => setRevision((value) => value + 1),
  };
}
