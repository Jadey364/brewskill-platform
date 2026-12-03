# UC-04 - Submit Practice Evidence (Barebone) Manual Testing Guide

Use the current integrated local target at [http://localhost:8080](http://localhost:8080).

**Important:** Preserve `.env`, signing keys and database volumes.

## Prerequisites

1. Ensure the backend is running with the latest Flyway migration (V11).
2. Ensure the frontend is running.
3. Have at least one user with the BARISTA role.
4. Have at least one user with the TRAINER or MANAGER role.
5. Have at least one Competency Group with Skills created (via UC-02).

## Test Scenario 1: Barista Submits Evidence

1. Log in as Barista.
2. Navigate to **Submit Evidence** in the sidebar.
3. Select a competency skill from the dropdown.
4. Enter a file URL (e.g., `https://example.com/video.mp4`).
5. Enter optional notes.
6. Click **Submit Evidence**.
7. **Expected:** Success message: "Evidence submitted successfully. Waiting for Trainer assessment."

## Test Scenario 2: Verify in Database

Connect to the database and check that the evidence was created:

```sql
-- Connect to the database
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill

-- Check the evidence was created
SELECT *
FROM practice_evidence
WHERE barista_id = <barista_user_id>;
```

**Expected:** One row with status = `PENDING`, correct `skill_id`, `file_url`, and `notes`.

## Test Scenario 3: Trainer Views Pending Evidence

1. Log in as Trainer.
2. Navigate to **Pending Assessments** in the sidebar.
3. **Expected:** Table shows the Barista's submission with:
   - Barista name
   - Skill name
   - Submission date
   - **Assess** button (for UC-05)

## Test Scenario 4: Authorization - Barista Cannot View Pending

1. Log in as Barista.
2. Try to navigate to `/workspace/barista/assessments/pending`.
3. **Expected:** Redirected or shown an **Access Denied** message.

## Test Scenario 5: Authorization - Trainer Cannot Submit

1. Log in as Trainer.
2. Try to navigate to `/workspace/trainer/practice/submit`.
3. **Expected:** Redirected or shown an **Access Denied** message.

## Test Scenario 6: Empty Skills List

1. Delete all competency skills from the database (or use a fresh database).
2. Log in as Barista.
3. Navigate to **Submit Evidence**.
4. **Expected:** Dropdown shows "No competency skills are currently available." and is disabled.

> **Caution:** Only delete competency skills in a disposable test database. Do not delete data from a shared or persistent database.

## Test Scenario 7: UI/UX Validation

1. Resize the browser to mobile width (< 768px).
2. **Expected:** Form remains usable and the dropdown is accessible.
3. Test keyboard navigation (Tab, Enter, Escape).
4. **Expected:** All form controls are keyboard accessible.
