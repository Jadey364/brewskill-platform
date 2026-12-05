# UC02 enhancement manual verification

Use existing gateway http://localhost:8080 and actual completed Trainer / approved
Manager credentials. No bypass/default user is provided. Preserve shared data.

1. Open Competency Models; check real global totals including archived records.
2. Create a uniquely named Group and a Skill with at least two Criteria. Enter a
   description, configure each meaningful1-5 guide, move the second Criterion up.
3. Save, reload, verify ID-independent observable order, descriptions and guide text.
4. Edit an unused Skill with0-100 continuous ranges; ranges include their minimum,
   exclude maximum except final100. Try overlaps/gaps/missing descriptions and retry.
5. Search Skill name using mixed case/spaces; retain its parent Group context.
   Combine status/scale/name/date sorting, reset and check totals stay unchanged.
6. Expand Usage and Dependencies. Compare persisted program/evidence/assessment
   counts, without private identities, contents or scores.
7. Duplicate Skill with a new name, then Group. Confirm active-only Group copy,
   independent definitions and no inherited relationships/protection.
8. Archive Skill, archive Group, try restoring Skill while parent archived. Restore
   Group and confirm the independently archived Skill stays archived, then restore it.
9. Check archived definitions are unavailable in new Training Program selections;
   historical Training Program details remain readable.
10. Try archiving a Skill with active program links or pending Evidence; expect
    actionable denial. Try deleting a nonempty Group or referenced Skill; expect denial.
11. Delete an unused empty Group after confirmation; cancel first to verify safety.
12. Open an assessed Skill: rubric edits are blocked; independent duplication works.
13. Edit fields then Cancel/Escape; choose Keep Editing, then explicit Discard.
    Reload with dirty fields and verify the browser's native leave confirmation.
14. Simulate network failure; input remains, retry available, repeated Save disabled.
15. Verify Trainer and Manager operations separately; anonymous/Barista/Admin and
    revoked accounts must fail direct API calls. Navigation is not authorization.
16. Check desktop/tablet/mobile, no page overflow, keyboard dialogs/menus/reorder,
    visible focus and text status. Capture genuine screenshots if supported.

Known downstream scoring/scope gaps remain in the design/report; no scoring or
consumer workflow redesign is part of these checks. Cuong review/CI/merge remain.
