/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.logging;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;

/**
 * The Class LogUtil.
 */
public class LogUtil {

	/**
	 * The Constant LOGGER_NAME.
	 */
	private static final String LOGGER_NAME = "Election-Information";
	/**
	 * The Constant LOGGER.
	 */
	private static final Logger LOGGER = LoggerFactory.getLogger(LOGGER_NAME);

	/**
	 * Non-public constructor
	 */
	private LogUtil() {
		throw new IllegalAccessError("Utility class");
	}

	/**
	 * Error.
	 *
	 * @param message the message
	 */
	public static void error(final String message) {
		if (LOGGER.isErrorEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.error(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Error.
	 *
	 * @param t       the t
	 * @param message the message
	 */
	public static void error(final Throwable t, final String message) {

		// If debug mode is on, the full stack trace will be printed as well
		debugWithError(t, message);

		if (LOGGER.isErrorEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.error(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Error.
	 *
	 * @param t the t
	 */
	public static void error(final Throwable t) {

		// If debug mode is on, the full stack trace will be printed as well
		debugWithError(t);

		if (LOGGER.isErrorEnabled()) {
			final String[] logFields = buildValues();
			LOGGER.error(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Warn.
	 *
	 * @param message the message
	 */
	public static void warn(final String message) {

		if (LOGGER.isWarnEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.warn(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Warn.
	 *
	 * @param t
	 * @param message
	 */
	public static void warn(final Throwable t, final String message) {

		if (LOGGER.isWarnEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.warn(buildLogPattern(logFields.length), logFields, t);
		}
	}

	/**
	 * Warn.
	 *
	 * @param actionOnResource the action on resource
	 * @param message          the message
	 */
	public static void warn(final ActionOnResource actionOnResource, final String message) {

		if (LOGGER.isWarnEnabled()) {
			final String[] logFields = buildValues(actionOnResource, message);
			LOGGER.warn(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Info.
	 *
	 * @param message the message
	 */
	public static void info(final String message) {

		if (LOGGER.isInfoEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.info(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Info.
	 *
	 * @param actionOnResource the action on resource
	 * @param message          the message
	 */
	public static void info(final ActionOnResource actionOnResource, final String message) {

		if (LOGGER.isInfoEnabled()) {
			final String[] logFields = buildValues(actionOnResource, message);
			LOGGER.info(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Debug.
	 *
	 * @param message the message
	 */
	public static void debug(final String message) {

		if (LOGGER.isDebugEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.debug(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Debug.
	 *
	 * @param actionOnResource the action on resource
	 * @param message          the message
	 */
	public static void debug(final ActionOnResource actionOnResource, final String message) {

		if (LOGGER.isDebugEnabled()) {
			final String[] logFields = buildValues(actionOnResource, message);
			LOGGER.debug(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Trace.
	 *
	 * @param message the message
	 */
	public static void trace(final String message) {

		if (LOGGER.isTraceEnabled()) {
			final String[] logFields = buildValues(message);
			LOGGER.trace(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Debug with error.
	 *
	 * @param t the t
	 */
	private static void debugWithError(final Throwable t) {

		if (LOGGER.isDebugEnabled()) {
			final List<String> messageList = buildMessageList();
			messageList.add(ExceptionUtils.getStackTrace(t));

			// for the secure logger message
			messageList.add("");

			final String[] logFields = new String[messageList.size()];
			messageList.toArray(logFields);

			LOGGER.debug(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Debug with error.
	 *
	 * @param t       the t
	 * @param message the message
	 */
	private static void debugWithError(final Throwable t, final String message) {

		if (LOGGER.isDebugEnabled()) {
			final List<String> messageList = buildMessageList();

			LogMessageUtil.handleLogMessage(messageList, message);

			messageList.add(ExceptionUtils.getStackTrace(t));

			// for the secure logger message
			messageList.add("");

			final String[] logFields = new String[messageList.size()];
			messageList.toArray(logFields);

			LOGGER.debug(buildLogPattern(logFields.length), (Object[]) logFields);
		}
	}

	/**
	 * Builds the values.
	 *
	 * @param actionOnResource the action on resource
	 * @param message          the message
	 * @return the string[]
	 */
	private static String[] buildValues(final ActionOnResource actionOnResource, final String message) {

		final List<String> messageList = buildMessageList();
		messageList.add(actionOnResource.toString());

		LogMessageUtil.handleLogMessage(messageList, message);

		// for the secure logger message
		messageList.add("");

		final String[] logFields = new String[messageList.size()];
		messageList.toArray(logFields);

		return logFields;
	}

	/**
	 * Builds the values.
	 *
	 * @param message the message
	 * @return the string[]
	 */
	private static String[] buildValues(final String message) {

		final List<String> messageList = buildMessageList();

		// for the action
		messageList.add("");

		LogMessageUtil.handleLogMessage(messageList, message);

		// for the secure logger message
		messageList.add("");

		final String[] logFields = new String[messageList.size()];
		messageList.toArray(logFields);

		return logFields;
	}

	/**
	 * Builds the values.
	 *
	 * @return the string[]
	 */
	private static String[] buildValues() {

		final List<String> messageList = buildMessageList();

		// for the action
		messageList.add("");

		LogMessageUtil.handleLogMessage(messageList, "");

		// for the secure logger message
		messageList.add("");

		final String[] logFields = new String[messageList.size()];
		messageList.toArray(logFields);

		return logFields;
	}

	/**
	 * Builds the log pattern.
	 *
	 * @param count the count
	 * @return the string
	 */
	private static String buildLogPattern(final int count) {

		StringBuilder str = new StringBuilder();

		for (int i = 0; i < count; i++) {
			str = str.append("{} | ");
		}

		return str.substring(0, str.length() - 3);
	}

	/**
	 * Gets the http servlet request.
	 *
	 * @return the http servlet request
	 */
	private static HttpServletRequest getHttpServletRequest() {
		final RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

		if (requestAttributes == null) {
			return null;
		} else {
			return ((ServletRequestAttributes) requestAttributes).getRequest();
		}
	}

	/**
	 * Gets the username.
	 *
	 * @return the username
	 */
	private static String getUsername() {

		final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || authentication.getName() == null) {
			return null;
		}

		return authentication.getName();
	}

	/**
	 * Builds the message list.
	 *
	 * @return the list
	 */
	private static List<String> buildMessageList() {

		final String threadName = Thread.currentThread().getName();
		final StackTraceElement stackTraceElement = Thread.currentThread().getStackTrace()[4];
		final String fullClassName = stackTraceElement.getClassName();
		final String className = fullClassName.substring(fullClassName.lastIndexOf('.') + 1);

		final List<String> messageList = new ArrayList<>();

		messageList.add(fullClassName);
		messageList.add(className + ".java");
		messageList.add(stackTraceElement.getMethodName());
		messageList.add(String.valueOf(stackTraceElement.getLineNumber()));
		messageList.add(threadName);

		final HttpServletRequest request = getHttpServletRequest();
		if (request == null) {
			// for the server ip
			messageList.add("");
			// for the client ip
			messageList.add("");
		} else {
			messageList.add(request.getLocalAddr());
			messageList.add(request.getRemoteAddr());
		}

		messageList.add("ONLINE VOTING");
		messageList.add("ADM");
		messageList.add(getUsername());

		LogMessageUtil.addRoles(messageList, request);
		LogMessageUtil.addElectionEventIdAndObjectId(messageList, request);

		return messageList;
	}

}
