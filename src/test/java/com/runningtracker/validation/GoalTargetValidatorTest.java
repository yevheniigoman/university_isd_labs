package com.runningtracker.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * REQ-F-15: a Target distance is accepted within [0.01, 1000] km, truncated toward zero beyond two
 * decimal places, and stored in whole metres.
 */
class GoalTargetValidatorTest {

    private final GoalTargetValidator validator = new GoalTargetValidator();

    @Test
    void givenMinimumTarget_whenNormalisingTarget_thenMinimumMetresAreReturned() {
        assertThat(validator.validateAndNormalise(new BigDecimal("0.01"))).isEqualTo(10);
    }

    @Test
    void givenMaximumTarget_whenNormalisingTarget_thenMaximumMetresAreReturned() {
        assertThat(validator.validateAndNormalise(new BigDecimal("1000"))).isEqualTo(1_000_000);
    }

    @Test
    void givenWholeKilometres_whenNormalisingTarget_thenMetresAreReturned() {
        assertThat(validator.validateAndNormalise(new BigDecimal("50"))).isEqualTo(50_000);
    }

    @Test
    void givenExtraPrecision_whenNormalisingTarget_thenValueIsTruncated() {
        assertThat(validator.validateAndNormalise(new BigDecimal("50.239"))).isEqualTo(50_230);
    }

    @Test
    void givenTargetBelowMinimum_whenNormalisingTarget_thenValidationExceptionIsThrown() {
        assertThatThrownBy(() -> validator.validateAndNormalise(new BigDecimal("0.009")))
                .isInstanceOf(GoalValidationException.class)
                .hasMessage("Target distance must be between 0.01 and 1000 km.");
        assertThatThrownBy(() -> validator.validateAndNormalise(BigDecimal.ZERO))
                .isInstanceOf(GoalValidationException.class)
                .hasMessage("Target distance must be between 0.01 and 1000 km.");
        assertThatThrownBy(() -> validator.validateAndNormalise(new BigDecimal("-1")))
                .isInstanceOf(GoalValidationException.class)
                .hasMessage("Target distance must be between 0.01 and 1000 km.");
    }

    @Test
    void givenTargetAboveMaximum_whenNormalisingTarget_thenValidationExceptionIsThrown() {
        assertThatThrownBy(() -> validator.validateAndNormalise(new BigDecimal("1000.01")))
                .isInstanceOf(GoalValidationException.class)
                .hasMessage("Target distance must be between 0.01 and 1000 km.");
    }
}
