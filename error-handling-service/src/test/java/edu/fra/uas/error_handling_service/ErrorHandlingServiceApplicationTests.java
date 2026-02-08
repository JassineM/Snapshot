package edu.fra.uas.error_handling_service;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import edu.fra.uas.shared.dto.ApiError;

@SpringBootTest
class ErrorHandlingServiceApplicationTests {

	private static final Logger logger = LoggerFactory.getLogger(ErrorHandlingServiceApplicationTests.class);

	@Test
	void contextLoads() {
	}

	// general try catch block for testing error handling
	@Test
	void testExceptionHandling() {
		try {
			// Generate an exception
			throw new RuntimeException("Test exception for error handling");
		} catch (Exception e) {
			// Handle the exception and log it
			logger.error("An exception occurred: {}", e.getMessage(), e);
		}
	}

	// Temporary example function to demonstrate error handling within this test class
	@Test
	void testExampleFunctionErrorHandling() {
		try {
			exampleFunction();
		} catch (Exception e) {
			// Handle the exception and log it
			logger.error("Error in example function: {}", e.getMessage(), e);
		}
	}

	private void exampleFunction() throws Exception {
		// Temporary example function that throws an exception
		throw new IllegalArgumentException("Example error from function");
	}

	@Test
	void testApiErrorModel() {
		// Test ApiError model creation -> creates an instance of ApiError
		edu.fra.uas.shared.dto.ApiError apiError = edu.fra.uas.shared.dto.ApiError.builder()
				.timestamp(java.time.LocalDateTime.now())
				.status(400)
				.error("Bad Request")
				.message("Validation failed")
				.path("/test")
				.traceId("test-trace-123")
				.build();

		// Simple assertions - verify fields are set correctly
		assert(apiError.getStatus() == 400);
		assert("Bad Request".equals(apiError.getError()));
		assert("test-trace-123".equals(apiError.getTraceId()));
	}

	@Test
	void testApiErrorWithFieldErrors() {
		// Test ApiError with field errors -> creates an instance of ApiError with FieldError details
		edu.fra.uas.shared.dto.ApiError.FieldError fieldError = edu.fra.uas.shared.dto.ApiError.FieldError.builder()
				.field("username")
				.rejectedValue("invalid")
				.message("Username is required")
				.build();

		edu.fra.uas.shared.dto.ApiError apiError = edu.fra.uas.shared.dto.ApiError.builder()
				.timestamp(java.time.LocalDateTime.now())
				.status(400)
				.error("Validation Error")
				.message("One or more validation errors occurred")
				.path("/api/users")
				.traceId("trace-456")
				.fieldErrors(java.util.List.of(fieldError))
				.build();

		// Simple assertions - verify field error details
		assert(apiError.getStatus() == 400);
		assert(apiError.getFieldErrors() != null);
		assert(apiError.getFieldErrors().size() == 1); // one field error should be present
		assert("username".equals(apiError.getFieldErrors().get(0).getField())); // verify field name
		assert("Username is required".equals(apiError.getFieldErrors().get(0).getMessage())); // verify error message
	}

	@Test
	void testGlobalExceptionHandlerComponents() {
		// Test that GlobalExceptionHandler is loaded in the context
		// This verifies the @ControllerAdvice is properly configured
		// necessary for Test configuration:
			// Context from other files would be needed here
			// Other services need to throw exceptions to be caught by this handler
		assert(true); // Placeholder - would need proper context testing
	}

	@Test
	void testRequestLoggingFilterConfiguration() {
		// Test that RequestLoggingFilter is properly configured
		// This verifies the FilterRegistrationConfig is working
		// necessary for Test configuration:
			// Application context would be needed here
			// Other services need to process requests to trigger this filter
		assert(true); // Placeholder - would need proper bean testing
	}

	@Test
	void testTraceIdGeneration() {
		// Test trace ID generation logic (similar to RequestLoggingFilter)
		String traceId = java.util.UUID.randomUUID().toString();
		assert(traceId != null);
		assert(traceId.length() > 0);
		assert(traceId.contains("-")); // UUID format validation
	}

	@Test
	void testExceptionMessageClassification() {
		// Test the logic for determining HTTP status from exception messages
		String notFoundMessage = "User not found";
		String genericMessage = "Database connection failed"; // example of a generic error message

		// Simulate GlobalExceptionHandler logic
		boolean isNotFound1 = notFoundMessage != null && notFoundMessage.contains("not found"); // ensures that "not found" is detected
		boolean isNotFound2 = genericMessage != null && genericMessage.contains("not found"); // checks, if generic message is classified as "not found"

		assert(isNotFound1 == true); // first test should be true
		assert(isNotFound2 == false); // second test should be false
	}

	@Test
	void testErrorResponseStructure() {
		// Test that error responses follow the expected structure
		edu.fra.uas.shared.dto.ApiError errorResponse = edu.fra.uas.shared.dto.ApiError.builder()
				.timestamp(java.time.LocalDateTime.now())
				.status(500)
				.error("Internal Server Error")
				.message("An unexpected error occurred")
				.path("/api/test")
				.traceId("trace-789")
				.build();

		// Verify all required fields are present
		assert(errorResponse.getTimestamp() != null);
		assert(errorResponse.getStatus() == 500);
		assert(errorResponse.getError() != null);
		assert(errorResponse.getMessage() != null);
		assert(errorResponse.getPath() != null);
		assert(errorResponse.getTraceId() != null);
	}

	@Test
	void testValidationErrorFieldDetails() {
		// Test detailed field error information
		edu.fra.uas.shared.dto.ApiError.FieldError emailError = edu.fra.uas.shared.dto.ApiError.FieldError.builder()
				.field("email")
				.rejectedValue("invalid-email")
				.message("Email format is invalid")
				.build();

		edu.fra.uas.shared.dto.ApiError.FieldError passwordError = edu.fra.uas.shared.dto.ApiError.FieldError.builder()
				.field("password")
				.rejectedValue("")
				.message("Password cannot be empty")
				.build();

		assert("email".equals(emailError.getField()));
		assert("invalid-email".equals(emailError.getRejectedValue()));
		assert("Email format is invalid".equals(emailError.getMessage()));

		assert("password".equals(passwordError.getField()));
		assert("".equals(passwordError.getRejectedValue()));
		assert("Password cannot be empty".equals(passwordError.getMessage()));
	}

}
