import { useCallback, useEffect, useState } from "react";
import { useAuth } from "../auth/useAuth.js";

const LIMIT = 100;

/**
 * Program filter options. BARISTA uses the self-only projection; TRAINER/MANAGER use the
 * scoped management list. Both are existing UC-03 contracts; the server re-authorizes the
 * selected programId, so these options are hints only.
 */
export function useProgramOptions(kind) {
  const { request } = useAuth();
  const [revision, setRevision] = useState(0);
  const [state, setState] = useState({
    loading: true,
    items: [],
    truncated: false,
  });

  useEffect(() => {
    let active = true;
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setState({ loading: true, items: [], truncated: false });

    const path =
      kind === "self"
        ? `/training/my-programs?page=0&size=${LIMIT}`
        : `/training-programs?page=0&size=${LIMIT}`;

    Promise.resolve()
      .then(() => request(path, { cache: "no-store" }))
      .then((data) => {
        if (!active) return;
        const rows = Array.isArray(data?.items) ? data.items : [];
        const items = rows
          .filter(
            (row) =>
              Number.isSafeInteger(row?.id) &&
              row.id > 0 &&
              typeof row?.name === "string",
          )
          .map((row) => ({ id: row.id, name: row.name }));
        setState({
          loading: false,
          items,
          truncated: Number(data?.totalElements) > items.length,
        });
      })
      .catch((error) => {
        if (active)
          setState({ loading: false, items: [], truncated: false, error });
      });
    return () => {
      active = false;
    };
  }, [request, kind, revision]);

  const retry = useCallback(() => {
    setState({ loading: true, items: [], truncated: false });
    setRevision((value) => value + 1);
  }, []);

  return { ...state, retry };
}
