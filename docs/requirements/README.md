# Requirements source and scope

Primary source: [POSE Report_Group 06.pdf](sources/POSE%20Report_Group%2006.pdf),
October 2026, 20 PDF pages. SHA-256:
`5d3058fa38b07b08f38e380be6ddd2ad24e74e6ff7717aa7630243c8e8b94ffc`.
Inspected on 2026-11-04. Page numbers here are PDF page indexes, starting at 1.

The initialization task fixes the eight-use-case catalogue and stack; the report
supplies detailed requirements and design references. Product source priority is
explicit owner instructions, approved report/design, recorded decisions, then
implementation evidence. Record conflicts; do not silently invent decisions.

- Pages 3–4: purpose, actors and competency-based workflow.
- Pages 5–7: FR-01 through FR-07, BR-01 through BR-03 and NFR-01 through NFR-04.
- Page 7: embedded Use Case Diagram.
- Pages 8–17: UC-01 through UC-08, main, alternate and exception flows.
- Page 18: embedded Class Diagram and full-resolution Class/Sequence links.
- Page 20: future work, outside this foundation's scope.

Actors: **BARISTA**, **TRAINER**, **MANAGER**. No role enum, authentication behavior
or authorization rules are implemented yet. All eight use cases are planned.

See the [use-case index](use-cases/README.md), [business rules](business-rules/README.md),
[design alignment](../design/README.md), and [traceability](../traceability/README.md).
Recommendations support UC-06; they are not a ninth official use case.
