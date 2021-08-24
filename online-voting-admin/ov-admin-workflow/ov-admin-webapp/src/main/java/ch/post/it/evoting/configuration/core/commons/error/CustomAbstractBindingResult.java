/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.error;

import org.springframework.validation.AbstractBindingResult;

/**
 * The Class CustomMapBindingResult.
 */
public class CustomAbstractBindingResult extends AbstractBindingResult {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2191152363702465845L;

	/**
	 * Instantiates a new custom abstract binding result.
	 *
	 * @param objectName the object name
	 */
	public CustomAbstractBindingResult(final String objectName) {
		super(objectName);
	}

	/**
	 * Gets the target.
	 *
	 * @return the target
	 * @see org.springframework.validation.AbstractBindingResult#getTarget()
	 */
	@Override
	public Object getTarget() {
		return null;
	}

	/**
	 * Gets the actual field value.
	 *
	 * @param field the field
	 * @return the actual field value
	 * @see org.springframework.validation.AbstractBindingResult#getActualFieldValue(java.lang.String)
	 */
	@Override
	protected Object getActualFieldValue(final String field) {
		return null;
	}

}
