# Task 15 — Test naming convention

Coding agent: OpenCode.
Scope: rename every `@Test` method to the `givenContext_whenAction_thenResult` convention. No test body, assertion, fixture, or production behaviour was changed. The user's deletion of redundant tests was preserved.

## Decisions

1. **All 93 remaining `@Test` methods were renamed, and only their names changed.** Each replacement targeted the exact `void oldName(` declaration in one test class. Helper and lifecycle methods (`cleanDatabase`, `register`, `saveTraining`, `setGoal`, `expectProgress`, and similar) were not renamed because they are not tests. Requirement: REQ-DP-1.

2. **Names describe the actual case, not a mechanical transformation of the old name.** For example, `rejectsWrongPasswordWithGenericMessage` became `givenRegisteredAccount_whenLoggingInWithWrongPassword_thenUnauthorizedWithGenericMessage`, and `truncatesRatherThanRoundsUp` became `givenRoundingWouldIncreaseDistance_whenNormalisingDistance_thenValueIsTruncated`. Where a class has several similar validator cases, the context segment distinguishes the input rather than repeating a generic "givenValidInput".

3. **The convention is applied with exactly two underscores.** Every test name has the shape `given…_when…_then…`; no additional underscores are used inside a segment, so the three parts remain easy to scan in test reports.

4. **Cross-references were updated where they named a renamed test.** `docs/traceabilitymatrix.md` now cites `TrainingEditTest.givenTrainingInPreviousMonth_whenMovingItToCurrentMonth_thenBothMonthTotalsChange`, `TrainingDeleteTest.givenOwnTraining_whenDeletingTraining_thenTrainingIsRemoved`, `GoalCrudTest.givenNoGoalForMonth_whenGettingGoal_thenNotFound`, and `GoalCrudTest.givenNoGoalForMonth_whenDeletingGoal_thenNotFound`. `logs/14_stage8_monthly_goals.md` now cites `GoalCrudTest.givenExistingGoal_whenSettingOutOfRangeTarget_thenBadRequestAndGoalUnchanged`. Requirement: REQ-DP-2.

5. **Pre-existing main-source Javadoc was reformatted by `spotless:apply`.** The formatter removed leading `<p>` tags and reflowed a few paragraphs in `domain/MonthlyGoal.java` and `domain/Training.java`. This is comment-only formatting required for `spotless:check` to pass; no code changed.

## Verification

- `mvn -B test` — 93 tests, 0 failures, 0 errors.
- `mvn -B spotless:check` — 0 files need changes.

## Notes

- `docs/traceabilitymatrix.md` no longer cites the four tests the user deleted as redundant: `GoalProgressTest.recomputesProgressAfterATrainingIsCreated`, `GoalProgressTest.recomputesProgressAfterATrainingIsDeleted`, `GoalProgressTest.recomputesProgressAfterATrainingIsReDatedAcrossMonths`, and `GoalCrudTest.returnsNotFoundForAnotherAccountsGoal`. The matrix note now states which guarantees those deletions left without dedicated tests.

## Requirement traceability

REQ-DP-1, REQ-DP-2.
