package com.healthmate.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private List<String> phoneViolations(String phone) {
        RegisterRequest request = new RegisterRequest();
        request.setPhone(phone);
        return validator.validate(request).stream()
                .map(v -> v.getPropertyPath().toString())
                .filter("phone"::equals)
                .toList();
    }

    @ParameterizedTest
    @ValueSource(strings = {"+977 9801234567", "+977-980-123-4567", "+9779801234567",
            "9801234567", "980123456", "01-4123456", "+1 (415) 555-2671", ""})
    void acceptsValidPhoneFormats(String phone) {
        assertThat(phoneViolations(phone)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "+977-abc", "12345", "++9771234567", "98012abc56"})
    void rejectsInvalidPhoneFormats(String phone) {
        assertThat(phoneViolations(phone)).containsExactly("phone");
    }
}
