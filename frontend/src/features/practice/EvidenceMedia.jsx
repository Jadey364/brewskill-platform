import { useEffect, useState } from "react";
import { Alert, LoadingSpinner } from "../../components/ui/index.js";
import { useAuth } from "../auth/useAuth.js";

export default function EvidenceMedia({ evidence }) {
  const { request } = useAuth();
  const [state, setState] = useState({ loading: true, url: null, error: "" });
  const mediaUrl = evidence?.mediaUrl;

  useEffect(() => {
    if (!mediaUrl) return undefined;
    let active = true;
    let objectUrl;
    setState({ loading: true, url: null, error: "" });
    request(mediaUrl, { responseType: "blob" })
      .then((blob) => {
        if (!active) return;
        objectUrl = URL.createObjectURL(blob);
        setState({ loading: false, url: objectUrl, error: "" });
      })
      .catch((err) => {
        if (active)
          setState({
            loading: false,
            url: null,
            error:
              err.message ||
              "Media file could not be loaded. Please try again later or contact support.",
          });
      });
    return () => {
      active = false;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [mediaUrl, request]);

  if (!mediaUrl) {
    return evidence?.fileUrl ? (
      <a href={evidence.fileUrl} target="_blank" rel="noreferrer">
        View file
      </a>
    ) : (
      <p className="text-muted">No media attached.</p>
    );
  }
  if (state.loading) return <LoadingSpinner label="Loading evidence media" />;
  if (state.error) return <Alert tone="error">{state.error}</Alert>;
  return evidence.mediaType === "video/mp4" ? (
    <video src={state.url} controls style={{ maxWidth: "100%" }} />
  ) : (
    <img src={state.url} alt="Practice evidence" style={{ maxWidth: "100%" }} />
  );
}
