/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.tenant;

import java.security.InvalidParameterException;

import ch.post.it.evoting.backoffice.election.information.election.event.service.exception.ElectionEventException;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

public interface TenantService {

	/**
	 * Retrieves the Tenant according to specified ID parameter.
	 *
	 * @param tenantId The Tenant ID.
	 * @return Tenant object. @see
	 * {@link ch.post.it.evoting.backoffice.election.information.model.entity}
	 * @throws InvalidParameterException
	 * @throws ElectionEventException
	 */
	Tenant getTenantById(final String tenantId);
}
