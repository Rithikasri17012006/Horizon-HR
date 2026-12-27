# Day 35 — Pair Code Review Template

> Fill this template after swapping repositories with your assigned partner. Do not mark items complete until actually reviewed.

## Review Metadata

| Field | Reviewer | Author |
| --- | --- | --- |
| Name | `[Your Name]` | `[Partner Name]` |
| Repository URL | `[Your Repo URL]` | `[Partner Repo URL]` |
| Branch / Commit Reviewed | `[branch @ commit]` | `[branch @ commit]` |
| Service / Module Reviewed | `[e.g., Employee Service]` | `[Partner Service]` |
| Review Date | `[YYYY-MM-DD]` | `[YYYY-MM-DD]` |

## Concept Mandate Criteria (Rows 5–6)

> Copy the exact wording from your HCL Concept Mandate sheet before starting the review.

| Row | Criterion | Pass / Needs Work / N/A | Notes & Evidence |
| --- | --- | --- | --- |
| Row 5 | `[Paste Concept Mandate row 5 here]` | `[ ]` | `[File, class, line numbers]` |
| Row 6 | `[Paste Concept Mandate row 6 here]` | `[ ]` | `[File, class, line numbers]` |

## Additional Engineering Checklist

- [ ] Input validation present on all write endpoints (`POST`, `PUT`, `PATCH`)
- [ ] Appropriate HTTP status codes (`201`, `200`, `204`, `400`, `404`, `409`)
- [ ] Entities not exposed directly (DTOs used)
- [ ] Consistent global exception handling
- [ ] Meaningful business-rule / edge-case tests
- [ ] No hardcoded secrets or credentials

## Findings Log

| ID | File / Class & Line | Issue Description | Severity (High/Med/Low) | Recommended Fix | Author Action |
| --- | --- | --- | --- | --- | --- |
| P-01 | `[file:line]` | `[description]` | `[ ]` | `[suggestion]` | `[Open/Fixed]` |
| P-02 | `[file:line]` | `[description]` | `[ ]` | `[suggestion]` | `[Open/Fixed]` |
| P-03 | `[file:line]` | `[description]` | `[ ]` | `[suggestion]` | `[Open/Fixed]` |

## Summary & Sign-Off

- **Strengths observed:** `[What was done well]`
- **Top priority fix:** `[Single most impactful improvement]`
- **Follow-up verification date:** `[YYYY-MM-DD]`
- **Reviewer signature:** `[Pending]`
- **Author acknowledgment:** `[Pending]`
