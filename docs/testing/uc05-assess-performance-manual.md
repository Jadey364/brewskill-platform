# UC-05 - Assess Performance Manual Testing Guide

Use the current integrated local target at http://localhost:8080.

Preserve `.env`, signing keys, and database volumes.

## Prerequisites

1. Ensure the backend is running with the latest Flyway migration (V11).
2. Ensure the frontend is running.
3. Have at least one user with the `BARISTA` role.
4. Have at least one user with the `TRAINER` role.
5. Have at least one Competency Group with Skills and Criteria created via UC-02.
6. Have at least one pending practice evidence submitted via UC-04.

## Test Scenario 1: Trainer Views Pending Evidence

1. Log in as a Trainer.
2. Navigate to **Pending Assessments** in the sidebar.

**Expected:**

The table shows pending evidence with the following information:

- Barista name
- Skill name
- Submission date
- **Assess** button

## Test Scenario 2: Trainer Assesses Evidence

1. Click the **Assess** button for a pending evidence item.

**Expected:**

The assessment dialog opens and displays:

- Evidence link (clickable)
- Notes from Barista
- Input fields for each criterion
- Total Score field
- Feedback textarea

2. Fill in scores for all criteria.
3. Enter the total score and feedback.
4. Click **Submit Assessment**.

**Expected:**

- Success message: `Assessment completed for <Barista Name>. Competency score recalculated.`
- Dialog closes.
- Evidence disappears from the pending list.

## Test Scenario 3: Verify in Database

Connect to the local PostgreSQL database and execute the following queries.

```sql
-- Check that the assessment was created
SELECT *
FROM assessments
WHERE barista_id = <barista_user_id>;

-- Check that criterion scores were saved
SELECT *
FROM criterion_scores
WHERE assessment_id = (
    SELECT id
    FROM assessments
    WHERE barista_id = <barista_user_id>
);

-- Check that the evidence status changed
SELECT status
FROM practice_evidence
WHERE barista_id = <barista_user_id>;

-- Check that the analytics score was updated
SELECT *
FROM analytics
WHERE user_id = <barista_user_id>;
```

Replace `<barista_user_id>` with the actual Barista user ID.

**Expected:**

- `assessments`: One row with `total_score` matching the entered value.
- `criterion_scores`: Rows matching the criterion IDs and scores entered.
- `practice_evidence`: `status = 'ASSESSED'`.
- `analytics`: `competency_score` equals the average of all assessments for this Barista.

## Test Scenario 4: Verify Skill Protection

1. Log in as a Trainer or Manager.
2. Navigate to **Competency Models**.
3. Try to edit the skill that was assessed.

**Expected:**

The system displays the following error message:

`Cannot modify skill because it is already linked to existing assessments.`

## Test Scenario 5: Missing Scores Validation

1. Open the assessment dialog for a pending evidence item.
2. Fill in scores for some criteria, leaving the remaining criteria blank.
3. Click **Submit Assessment**.

**Expected:**

The system displays the following error message:

`Please provide a score for all assessment criteria.`

The assessment should not be submitted.

## Test Scenario 6: Authorization - Barista Cannot Assess

1. Log in as a Barista.
2. Try to navigate directly to:

   `http://localhost:8080/workspace/barista/assessments/pending`

**Expected:**

- The Barista is redirected, or
- An **Access Denied** message is displayed.

The Barista must not be able to access the pending assessment interface.

## Test Scenario 7: Multiple Assessments Average

1. Submit another practice evidence item for a different skill.
2. Log in as a Trainer.
3. Assess the new evidence with a score different from the first assessment.
4. Check the analytics table:

```sql
SELECT *
FROM analytics
WHERE user_id = <barista_user_id>;
```

Replace `<barista_user_id>` with the actual Barista user ID.

**Expected:**

`competency_score` equals the average of all assessments for this Barista.

## Test Scenario 8: UC-07 Integration - Certification Eligibility

1. Ensure the Barista's average competency score is greater than or equal to `80.0`.
2. Log in as a Manager.
3. Navigate to **Certifications**.
4. Click the **Eligible Baristas** tab.

**Expected:**

The Barista appears in the eligible list with their competency score.

## Test Scenario 9: UI/UX Validation

### Responsive layout

1. Resize the browser to mobile width (less than `768px`).
2. Open the pending assessments table and an assessment dialog.

**Expected:**

The table and dialog remain usable at mobile width.

### Keyboard navigation

1. Open the assessment dialog.
2. Test keyboard navigation using `Tab`, `Enter`, and `Escape`.

**Expected:**

- All form controls are keyboard accessible.
- `Escape` closes the dialog.
