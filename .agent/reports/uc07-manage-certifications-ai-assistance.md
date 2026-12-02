# UC-07 development assistance log
Date: 2026-11-28. Feature: UC-07 Manage Certifications.
Human reviewer: Bích, pending.
Sources read: owner's UC-07 implementation request; official assignments;
repository instructions/rules; UC-07 owner attachment; report pages 15-16 and
conceptual page-18 Certificate entity; UI design system; existing Identity/
security/HTTP/UI/test conventions; UC-02 and UC-08 patterns. Full external
diagrams remain unavailable. Generated/edited artifacts are listed below.

AI assistance covered the feature plan, implementation design, Java/SQL/React,
route/navigation/security integration, and technical documentation. Corrections
from actual checks included SecurityConfig path matching (context-path `/api`
stripping), frontend `feature.js` shape alignment with `navigation.js`
expectations, and Dialog `open` prop requirement. Rejected scope: fabricated
assessment records, scoring weights/thresholds, certificate PDF generation,
other business-module implementation, destructive resets, and speculative
analytics integration.

Actual verification and limits: see
[uc07-manage-certifications-verification.md](uc07-manage-certifications-verification.md).
