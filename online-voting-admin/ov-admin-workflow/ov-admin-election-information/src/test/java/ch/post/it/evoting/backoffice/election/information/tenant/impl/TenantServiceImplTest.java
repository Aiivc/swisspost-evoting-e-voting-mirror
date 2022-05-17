/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.tenant.impl;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.security.InvalidParameterException;
import java.util.Optional;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.TenantRepository;
import ch.post.it.evoting.backoffice.election.information.tenant.exception.TenantNotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class TenantServiceImplTest {

	private static final String existingTenantId = "Existing_Tenant";

	private static final String nonExistingTenantId = "Non_Existing_Tenant";

	@InjectMocks
	private final TenantServiceImpl tenantService = new TenantServiceImpl();

	@Mock
	private TenantRepository tenantRepository;

	@Test(expected = InvalidParameterException.class)
	public void testEmptyTenantId() {
		tenantService.getTenantById("");
	}

	@Test(expected = InvalidParameterException.class)
	public void testNullTenantId() {
		tenantService.getTenantById(null);
	}

	@Test
	public void testExistingTenantId() {
		final Tenant retrievedTenant = new Tenant();
		retrievedTenant.setId(existingTenantId);

		when(tenantRepository.findById(existingTenantId)).thenReturn(Optional.of(retrievedTenant));

		final Tenant tenant = tenantService.getTenantById(existingTenantId);

		assertEquals(existingTenantId, tenant.getId());
	}

	@Test(expected = TenantNotFoundException.class)
	public void testNonExistingTenantId() {
		when(tenantRepository.findById(nonExistingTenantId)).thenReturn(Optional.empty());

		tenantService.getTenantById(nonExistingTenantId);
	}

}
