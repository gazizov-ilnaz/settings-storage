package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.ExceptionDto;
import com.gik.settingsstorage.exception.DuplicateAccountException;
import com.gik.settingsstorage.exception.InvalidCredentialsException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@ControllerAdvice
public class ExceptionsController {
	private static final Logger log = LoggerFactory.getLogger(ExceptionsController.class);

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ExceptionDto> handleException(Exception exception) {
		HttpStatus status = resolveStatus(exception);
		log.error("Unhandled exception", exception);

		String message = isSafeToExpose(exception) ? exception.getMessage() : "Internal server error";

		return new ResponseEntity<>(new ExceptionDto(status.value(), message), buildHeaders(), status);
	}

	@ExceptionHandler(DuplicateAccountException.class)
	public ResponseEntity<ExceptionDto> handleDuplicateAccount(DuplicateAccountException e) {
		return new ResponseEntity<>(new ExceptionDto(HttpStatus.CONFLICT.value(), e.getMessage()), buildHeaders(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ExceptionDto> handleInvalidCredentials(InvalidCredentialsException e) {
		return new ResponseEntity<>(new ExceptionDto(HttpStatus.UNAUTHORIZED.value(), e.getMessage()), buildHeaders(), HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ExceptionDto> handleDataIntegrity(DataIntegrityViolationException e) {
		log.error("Data integrity violation", e);
		return new ResponseEntity<>(new ExceptionDto(HttpStatus.CONFLICT.value(), "Data conflict: resource already exists"), buildHeaders(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ExceptionDto> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
		return new ResponseEntity<>(new ExceptionDto(HttpStatus.BAD_REQUEST.value(), "Invalid path variable type"), buildHeaders(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ExceptionDto> handleNotReadable(HttpMessageNotReadableException e) {
		return new ResponseEntity<>(new ExceptionDto(HttpStatus.BAD_REQUEST.value(), "Malformed JSON body"), buildHeaders(), HttpStatus.BAD_REQUEST);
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

	private HttpStatus resolveStatus(Exception exception) {
		if (exception instanceof DuplicateAccountException) {
			return HttpStatus.CONFLICT;
		}
		if (exception instanceof IllegalArgumentException) {
			return HttpStatus.BAD_REQUEST;
		}
		if (exception instanceof EntityNotFoundException) {
			return HttpStatus.NOT_FOUND;
		}
		if (exception instanceof AccessDeniedException) {
			return HttpStatus.FORBIDDEN;
		}
		if (exception instanceof UsernameNotFoundException) {
			return HttpStatus.UNAUTHORIZED;
		}
		if (exception instanceof InvalidCredentialsException) {
			return HttpStatus.UNAUTHORIZED;
		}
		return HttpStatus.INTERNAL_SERVER_ERROR;
	}

	private boolean isSafeToExpose(Exception exception) {
		return exception instanceof IllegalArgumentException
				|| exception instanceof EntityNotFoundException
				|| exception instanceof UsernameNotFoundException
				|| exception instanceof DuplicateAccountException
				|| exception instanceof InvalidCredentialsException
				|| exception instanceof AccessDeniedException;
	}

	private HttpHeaders buildHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return headers;
	}
}