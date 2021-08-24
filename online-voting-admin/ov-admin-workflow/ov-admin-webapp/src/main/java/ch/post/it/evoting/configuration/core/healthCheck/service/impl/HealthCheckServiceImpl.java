/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.healthCheck.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.configuration.core.healthCheck.service.HealthCheckService;
import ch.post.it.evoting.configuration.model.repository.UserRepository;

/**
 * The Class HealthCheckServiceImpl.
 */
@Service
public class HealthCheckServiceImpl implements HealthCheckService {

	/**
	 * The user repository.
	 */
	@Autowired
	private UserRepository userRepository;

	/**
	 * Health check.
	 *
	 * @return the long
	 */
	@Override
	public Long healthCheck() {
		return userRepository.count();
	}
}
