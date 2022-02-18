/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.healthCheck.service;

/**
 * The Interface HealthCheckService.
 */
public interface HealthCheckService {

	/**
	 * Health check.
	 *
	 * @return the long
	 */
	Long healthCheck();
}
