# Task 16 — Full conversation summary

Coding agent: OpenCode.
Scope: condense the work and human decisions from the whole conversation into one reference log. This says what was built and why; it does not restate the full specifications.

## Specification files

- **Original brief:** `spec/SPEC_running_tracker.md` — the short running-tracker description that started elicitation.
- **Parent specification:** `spec/SPEC_running_tracker_v1.md` — the IEEE 830-aligned v1 specification. It defines `REQ-F-1`–`REQ-F-14`, the non-functional and development-process requirements, and the acceptance criteria. **This file was not to be modified after approval.**
- **Addendum 1:** `spec/SPEC_running_tracker_v1_addendum_1_monthly_goals.md` — the only addendum, defining `REQ-F-15` (monthly distance goals), its definitions, compatibility clauses, and six acceptance criteria `AC-1`–`AC-6`.

New requirements were deliberately kept in separate addenda rather than edited into the parent specification. The addendum also amends `REQ-NF-3`'s table count from two tables to three.

## Work completed

1. **Requirements elicitation and specification.** The brief was turned into `SPEC_running_tracker_v1.md` through Socratic elicitation by requirement ID. The specification, tickets, traceability matrix, implementation plan, risk log, and OpenAPI contract were created.
2. **Staged implementation.** The backend was built test-first in eight stages: schema, authentication, validation and Month aggregation, Training creation, read endpoints, edit/delete, Month Comparison Chart data, and monthly goals. Ticket 13 (chart rendering) was skipped as frontend-only.
3. **Addendum feature.** `REQ-F-15` was specified as addendum 1, then implemented test-first: goal validation, CRUD, derived progress, twelve-Month listing, and isolation/error behaviour.
4. **Documentation and test hygiene.** Javadoc was completed, redundant tests were deleted by the human, every remaining test was renamed to `givenContext_whenAction_thenResult`, the traceability matrix was corrected, and a `Tests` column was added and kept in sync with later test removals.

## Main human decisions

| Area | Decision |
|---|---|
| Product scope | Backend REST API only; no frontend forms or chart rendering. |
| Authentication | Real server-side authentication because accounts support multiple devices. Register and login only; no logout, password change, or password reset in v1. |
| Sessions | Server-maintained sessions; persistent client cookie with no session lifetime. |
| Passwords | BCrypt hashes only; plaintext is never stored, logged, or compared. |
| Training term | **Training** is canonical; **Run** was retired. |
| Training fields | Date, Distance, and Duration are required. Distance and Duration must be greater than zero. |
| Training Date | No earliest date. The server rejects dates later than `serverToday + 1`; the one-day tolerance covers clients ahead of the server. Date changes may move a Training across Months. |
| Training Distance | Accepted in `[0.01, 100] km`, to two decimal places, stored in whole metres. Extra precision is truncated toward zero, never rounded. |
| Training Duration | Stored in whole seconds; sub-second components are truncated, never rounded. |
| History | All of the account's Trainings, newest first, grouped by Month, with each Month's total as its heading; no pagination or truncation. |
| Edit and delete | Trainings are editable and deletable, with edit pre-filled. Deletion is permanent and requires confirmation. |
| Month total | Computed from current Trainings on every request; never persisted or cached. |
| Month Comparison Chart | Per-month totals only, never cumulative and never with a target or goal line. Always twelve Months ending with the current Month, oldest first, with empty Months shown as zero. Goals must not appear on the chart. |
| Scale and data | Relational database, approximately 5,000 Trainings per account. v1 excludes HTTPS, login rate limiting, session expiry, and backups. |
| Testing process | Test-first development is mandatory for behaviour-bearing requirements; pure schema tickets may skip tests. |
| Logging | One decision log per task, recording rationale and requirement IDs (`REQ-DP-2`). |
| Javadoc | Public code must document purpose, arguments, return values, exceptions, and snippets for complex logic. Constructors must not be described as merely "creating an instance". |
| Formatting | Spotless with `googleJavaFormat` style `AOSP`; `mvn -B spotless:check` must pass. |
| Monthly goals | Goals live in a separate addendum, not the parent spec. Target distance is `[0.01, 1000] km`, stored in whole metres, normalised by truncation. |
| Goal cardinality | At most one goal per account per Month, enforced by a unique `(user_id, goal_month)` constraint. `PUT` replaces an existing goal. |
| Goal progress | Progress is derived, never stored: completed = Month total, remaining floored at zero, percent rounded half-up to one decimal and uncapped. |
| Goal listing | The twelve-Month Month Comparison Range, oldest first, omitting Months without a goal. |
| Goal errors | Absent goal and another account's goal both return the same `404 "Goal not found."`. |
| Goal criteria | Addendum criteria are `AC-1`–`AC-6`; the former `AC-5` and `AC-7` were removed and the remainder renumbered. |
| Test names | Every test follows `givenContext_whenAction_thenResult`, with exactly two underscores. Helper and lifecycle methods keep their names. |
| Test cleanup | Redundant tests were deleted on human request; the traceability matrix must not reference tests that no longer exist. |

## Current state

- Implementation covers the parent specification's backend requirements plus `REQ-F-15`; ticket 13 remains out of scope.
- Latest source scan finds **87 `@Test` methods**. The traceability matrix has **no references to deleted tests** and documents the current coverage gaps.
- The last full green run recorded 93 tests before the most recent human deletions. No code was changed during the final documentation-only updates.
- All work remains uncommitted on branch `main`.

## Requirement traceability

REQ-DP-1, REQ-DP-2.

## Specification changes

- None. This summary only records existing work and decisions.
