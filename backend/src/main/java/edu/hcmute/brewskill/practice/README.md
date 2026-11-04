# Practice boundary

Practice evidence and authorized image/video handling. Requirement mapping: UC-04.

Status: planned; no use case implemented. Review approved requirements and related
Class/Sequence Diagrams before defining classes, persistence or API contracts.

Add `controller`, `service`, `service/impl`, `dto`, `entity`, `dao`, `mapper`, and
`domain` packages only when needed by an approved implementation slice.
Controllers call a service interface/facade; implementations orchestrate domain and
DAO collaborators. Other modules use the public facade, never internal persistence.
