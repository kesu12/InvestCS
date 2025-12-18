package com.example.InvestCS.validation;

import com.example.InvestCS.dto.AddPortfolioItemRequest;

import com.example.InvestCS.dto.UpdatePortfolioItemRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class InputValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testAddPortfolioItemRequest_ValidInput() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(1L);
        request.setQuantity(1);
        request.setCustomPrice(new BigDecimal("25.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }

    @Test
    void testAddPortfolioItemRequest_NullSkinId() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(null);
        request.setQuantity(1);
        request.setCustomPrice(new BigDecimal("25.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("required");
    }

    @Test
    void testAddPortfolioItemRequest_NegativeQuantity() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(1L);
        request.setQuantity(-1);
        request.setCustomPrice(new BigDecimal("25.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("at least 1");
    }

    @Test
    void testAddPortfolioItemRequest_ZeroQuantity() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(1L);
        request.setQuantity(0);
        request.setCustomPrice(new BigDecimal("25.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("at least 1");
    }

    @Test
    void testAddPortfolioItemRequest_NegativePrice() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(1L);
        request.setQuantity(1);
        request.setCustomPrice(new BigDecimal("-10.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("negative");
    }

    @Test
    void testAddPortfolioItemRequest_InvalidFloatValue() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(1L);
        request.setQuantity(1);
        request.setFloatValue(new BigDecimal("2.0"));
        request.setCustomPrice(new BigDecimal("25.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("1.0");
    }

    @Test
    void testUpdatePortfolioItemRequest_ValidInput() {
        UpdatePortfolioItemRequest request = new UpdatePortfolioItemRequest();
        request.setQuantity(2);
        request.setCustomPrice(new BigDecimal("30.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<UpdatePortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }

    @Test
    void testUpdatePortfolioItemRequest_NegativeQuantity() {
        UpdatePortfolioItemRequest request = new UpdatePortfolioItemRequest();
        request.setQuantity(-1);
        request.setCustomPrice(new BigDecimal("30.00"));
        request.setUseMarketPrice(false);

        Set<ConstraintViolation<UpdatePortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("at least 1");
    }

    @Test
    void testBoundaryValues_FloatValue() {
        AddPortfolioItemRequest request = new AddPortfolioItemRequest();
        request.setSkinId(1L);
        request.setQuantity(1);
        request.setCustomPrice(new BigDecimal("25.00"));
        request.setUseMarketPrice(false);

        request.setFloatValue(new BigDecimal("0.0"));
        Set<ConstraintViolation<AddPortfolioItemRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();

        request.setFloatValue(new BigDecimal("1.0"));
        violations = validator.validate(request);
        assertThat(violations).isEmpty();

        request.setFloatValue(new BigDecimal("-0.1"));
        violations = validator.validate(request);
        assertThat(violations).isNotEmpty();

        request.setFloatValue(new BigDecimal("1.1"));
        violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }
}

