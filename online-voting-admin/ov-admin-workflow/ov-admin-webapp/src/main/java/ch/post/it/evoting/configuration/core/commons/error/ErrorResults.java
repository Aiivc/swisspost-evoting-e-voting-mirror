/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.error;

import java.util.List;

import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;

/**
 * The Class ErrorResults.
 */
public class ErrorResults {

	/**
	 * The Constant CUSTOM_BINDING.
	 */
	private static final String CUSTOM_BINDING = "CustomBinding";

	/**
	 * Creates the abstract binding result.
	 *
	 * @return the abstract binding result
	 */
	public static AbstractBindingResult createAbstractBindingResult() {
		return new CustomAbstractBindingResult(CUSTOM_BINDING);
	}

	/**
	 * Builds the response errors.
	 *
	 * @param responseErrors the response errors
	 * @param resourceName   the resource name
	 * @param fieldErrors    the field errors
	 */
	public static void buildResponseErrors(final List<ResponseError> responseErrors, final String resourceName, final List<FieldError> fieldErrors) {

		for (final FieldError fieldError : fieldErrors) {
			final String errorMessage = fieldError.getDefaultMessage();

			if (errorMessage == null) {
				responseErrors.add(ResponseError.createError(resourceName, fieldError.getField(), fieldError.getCode()));
			} else {
				responseErrors.add(ResponseError.createError(resourceName, fieldError.getField(), fieldError.getCode(), errorMessage));
			}
		}
	}

	/**
	 * Builds the all errors.
	 *
	 * @param responseErrors the response errors
	 * @param resourceName   the resource name
	 * @param objectErrors   the object errors
	 */
	public static void buildAllErrors(final List<ResponseError> responseErrors, final String resourceName, final List<ObjectError> objectErrors) {

		for (final ObjectError objectError : objectErrors) {
			final String[] codeFields = objectError.getCode().split("\\.");
			responseErrors.add(ResponseError.createError(resourceName, codeFields[0], objectError.getCode()));
		}
	}
}
