/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class LoggingAspect.
 */
@Aspect
public class LoggingAspect {

	/**
	 * Log entry calls.
	 *
	 * @param joinPoint the join point
	 */
	@Before("execution(* ch.post.it.evoting.configuration.core..*.*(..))")
	public void logEntryCalls(final JoinPoint joinPoint) {

		if (joinPoint == null) {
			return;
		}

		if (hide(joinPoint.getSignature().getName())) {
			return;
		}

		final String method = "Entering: " + joinPoint.getSignature().toShortString();

		LogUtil.trace(method);
	}

	/**
	 * Log leaving calls.
	 *
	 * @param joinPoint the join point
	 */
	@After("execution(* ch.post.it.evoting.configuration.core..*.*(..))")
	public void logLeavingCalls(final JoinPoint joinPoint) {

		if (hide(joinPoint.getSignature().getName())) {
			return;
		}

		final String method = "Leaving: " + joinPoint.getSignature().toShortString();

		LogUtil.trace(method);
	}

	/**
	 * Hide.
	 *
	 * @param methodName the method name
	 * @return true, if successful
	 */
	private boolean hide(final String methodName) {

		return "getCurrentTranslationLocale".equals(methodName) || "matches".equals(methodName);
	}
}
