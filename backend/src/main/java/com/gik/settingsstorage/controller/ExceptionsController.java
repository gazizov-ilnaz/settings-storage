package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.ExceptionDto;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

@ControllerAdvice
public class ExceptionsController {

	@ExceptionHandler(Throwable.class)
	public ResponseEntity<ExceptionDto> handleException(Throwable throwable) {
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

		if (throwable instanceof IllegalArgumentException) {
			status = HttpStatus.BAD_REQUEST;
		} else if (throwable instanceof jakarta.persistence.EntityNotFoundException) {
			status = HttpStatus.NOT_FOUND;
		} else if (throwable instanceof org.springframework.security.access.AccessDeniedException) {
			status = HttpStatus.UNAUTHORIZED;
		} else if (throwable instanceof org.springframework.security.core.userdetails.UsernameNotFoundException) {
			status = HttpStatus.UNAUTHORIZED;
		}

		ExceptionDto responseBody = new ExceptionDto(status.value(), throwable.getMessage());

		return new ResponseEntity<>(responseBody, buildHeaders(), status);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ExceptionDto> handleValidationExceptions(MethodArgumentNotValidException exception) {
		HttpStatus status = HttpStatus.BAD_REQUEST;

        String errorMessage = exception.getBindingResult()
                .getFieldErrors().stream()
                .map(error -> "\n" + error.getDefaultMessage())
                .collect(Collectors.joining(" "));

        ExceptionDto responseBody = new ExceptionDto(status.value(), errorMessage);

        return new ResponseEntity<>(responseBody, buildHeaders(), status);
	}

	private HttpHeaders buildHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return headers;
	}
}
