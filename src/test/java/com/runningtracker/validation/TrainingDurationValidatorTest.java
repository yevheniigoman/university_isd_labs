package com.runningtracker.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * REQ-F-7: Duration is required, greater than zero, and stored in whole seconds by truncation,
 * never rounding.
 */
class TrainingDurationValidatorTest {

    private final TrainingDurationValidator validator = new TrainingDurationValidator();

    @Test
    void givenOneSecond_whenTruncatingDuration_thenOneSecondIsReturned() {
        assertThat(validator.validateAndTruncate(BigDecimal.ONE)).isEqualTo(1);
    }

    @Test
    void givenWholeSeconds_whenTruncatingDuration_thenSecondsAreUnchanged() {
        assertThat(validator.validateAndTruncate(new BigDecimal("3600"))).isEqualTo(3600);
    }

    @Test
    void givenSubSecondComponent_whenTruncatingDuration_thenFractionIsDropped() {
        assertThat(validator.validateAndTruncate(new BigDecimal("1.9"))).isEqualTo(1);
    }

    @Test
    void givenFractionNearNextSecond_whenTruncatingDuration_thenValueIsNotRoundedUp() {
        assertThat(validator.validateAndTruncate(new BigDecimal("2.999"))).isEqualTo(2);
    }

    @Test
    void givenLargeDuration_whenTruncatingDuration_thenSecondsAreReturned() {
        assertThat(validator.validateAndTruncate(new BigDecimal("360000"))).isEqualTo(360_000);
    }

    @Test
    void givenZeroDuration_whenTruncatingDuration_thenValidationExceptionIsThrown() {
        assertThatThrownBy(() -> validator.validateAndTruncate(BigDecimal.ZERO))
                .isInstanceOf(TrainingValidationException.class)
                .hasMessage("Duration must be greater than zero.");
    }

    @Test
    void givenNegativeDuration_whenTruncatingDuration_thenValidationExceptionIsThrown() {
        assertThatThrownBy(() -> validator.validateAndTruncate(new BigDecimal("-1")))
                .isInstanceOf(TrainingValidationException.class)
                .hasMessage("Duration must be greater than zero.");
    }

    @Test
    void givenFractionalSecondBelowOne_whenTruncatingDuration_thenValidationExceptionIsThrown() {
        assertThatThrownBy(() -> validator.validateAndTruncate(new BigDecimal("0.9")))
                .isInstanceOf(TrainingValidationException.class)
                .hasMessage("Duration must be greater than zero.");
    }

    @Test
    void givenMissingDuration_whenTruncatingDuration_thenValidationExceptionIsThrown() {
        assertThatThrownBy(() -> validator.validateAndTruncate(null))
                .isInstanceOf(TrainingValidationException.class)
                .hasMessage("Duration is required.");
    }
}
