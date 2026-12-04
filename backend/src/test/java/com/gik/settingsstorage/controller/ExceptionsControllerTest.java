package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.ExceptionDto;
import com.gik.settingsstorage.exception.DuplicateAccountException;
import com.gik.settingsstorage.exception.InvalidCredentialsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionsControllerTest {

    private final ExceptionsController controller = new ExceptionsController();

    @SuppressWarnings("unused")
    private void dummyMethod(Object body) {
    }

    @Test
    void duplicateAccountIsConflict() {
        ResponseEntity<ExceptionDto> response = controller.handleDuplicateAccount(
                new DuplicateAccountException("Login already used"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("Login already used", response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
    }

    @Test
    void invalidCredentialsIsUnauthorized() {
        ResponseEntity<ExceptionDto> response = controller.handleInvalidCredentials(
                new InvalidCredentialsException("Invalid login or password"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid login or password", response.getBody().getMessage());
    }

    @Test
    void dataIntegrityViolationIsConflictWithGenericMessage() {
        ResponseEntity<ExceptionDto> response = controller.handleDataIntegrity(
                new DataIntegrityViolationException("constraint"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Data conflict: resource already exists", response.getBody().getMessage());
    }

    @Test
    void typeMismatchIsBadRequest() {
        MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "abc", int.class, "id", null, new NumberFormatException("bad"));

        ResponseEntity<ExceptionDto> response = controller.handleTypeMismatch(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid path variable type", response.getBody().getMessage());
    }

    @Test
    void malformedJsonIsBadRequest() {
        ResponseEntity<ExceptionDto> response = controller.handleNotReadable(
                new HttpMessageNotReadableException("bad", new MockHttpInputMessage(new byte[0])));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Malformed JSON body", response.getBody().getMessage());
    }

    @Test
    void validationErrorsAreBadRequest() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "dto");
        bindingResult.addError(new FieldError("dto", "login", "Login is required"));
        MethodParameter methodParameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", Object.class), 0);
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(methodParameter, bindingResult);

        ResponseEntity<ExceptionDto> response = controller.handleValidationExceptions(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Login is required"));
    }

    @Test
    void illegalArgumentIsBadRequest() {
        ResponseEntity<ExceptionDto> response = controller.handleException(new IllegalArgumentException("bad input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("bad input", response.getBody().getMessage());
    }

    @Test
    void entityNotFoundIsNotFound() {
        ResponseEntity<ExceptionDto> response = controller.handleException(new EntityNotFoundException("missing"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("missing", response.getBody().getMessage());
    }

    @Test
    void accessDeniedIsForbidden() {
        ResponseEntity<ExceptionDto> response = controller.handleException(new AccessDeniedException("denied"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("denied", response.getBody().getMessage());
    }

    @Test
    void usernameNotFoundIsUnauthorized() {
        ResponseEntity<ExceptionDto> response = controller.handleException(new UsernameNotFoundException("unknown"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("unknown", response.getBody().getMessage());
    }

    @Test
    void unexpectedExceptionHidesMessage() {
        ResponseEntity<ExceptionDto> response = controller.handleException(new RuntimeException("secret details"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal server error", response.getBody().getMessage());
    }
}
