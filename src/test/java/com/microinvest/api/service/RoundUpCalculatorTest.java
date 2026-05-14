package com.microinvest.api.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoundUpCalculatorTest {

    private final RoundUpCalculator calculator = new RoundUpCalculator();

    @ParameterizedTest
    @CsvSource({
            "3.50, 0.5000",
            "4.00, 0.0000",
            "0.01, 0.9900",
            "10.20, 0.8000"
    })
    void spareChangeExamples(String purchase, String expected) {
        assertThat(calculator.spareChange(new BigDecimal(purchase))).isEqualByComparingTo(new BigDecimal(expected));
    }

    @Test
    void rejectsNonPositive() {
        assertThatThrownBy(() -> calculator.spareChange(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
    }
}
