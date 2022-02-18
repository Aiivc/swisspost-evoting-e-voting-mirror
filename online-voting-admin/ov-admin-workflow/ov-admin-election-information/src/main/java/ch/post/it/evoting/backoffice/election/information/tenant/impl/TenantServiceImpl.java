/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.tenant.impl;

import java.security.InvalidParameterException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.TenantRepository;
import ch.post.it.evoting.backoffice.election.information.tenant.TenantService;
import ch.post.it.evoting.backoffice.election.information.tenant.exception.TenantNotFoundException;

@Service
public class TenantServiceImpl implements TenantService {

	@Autowired
	private TenantRepository tenantRepository;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Tenant getTenantById(final String tenantId) {

		final String validTenantId = Optional.ofNullable(tenantId).filter(s -> !s.isEmpty())
				.orElseThrow(() -> new InvalidParameterException("Tenant ID could NOT be null."));

		final Tenant tenant = Optional.ofNullable(tenantRepository.findOne(validTenantId))
				.orElseThrow(() -> new TenantNotFoundException(String.format("No Tenant found in repository for this ID: %s", tenantId)));

		LogUtil.info(ActionOnResource.READ, "Tenant retrieved successfully: " + tenant.getId());

		return tenant;
	}
}
