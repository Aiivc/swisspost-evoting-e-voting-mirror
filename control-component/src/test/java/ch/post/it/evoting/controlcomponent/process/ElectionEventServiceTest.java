/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.KeystoreRepository;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.Tenant;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.TenantService;

@DisplayName("ElectionEventService")
class ElectionEventServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final String CURRENT_TENANT_ID = "current-tenant";
	private static final String OTHER_TENANT_ID = "other-tenant";

	@Nested
	@DisplayName("verifyElectionEventIdUniqueness called with")
	class VerifyElectionEventIdUniquenessTest {

		private static ContextHolder contextHolder;
		private static TenantService tenantService;
		private static ElectionEventService electionEventService;

		private String electionEventId;

		@BeforeAll
		static void setUpAll() {
			contextHolder = mock(ContextHolder.class);
			tenantService = mock(TenantService.class);
			final ElectionEventRepository electionEventRepository = mock(ElectionEventRepository.class);
			final ElectionEventStateRepository electionEventStateRepository = mock(ElectionEventStateRepository.class);
			electionEventService = new ElectionEventService(contextHolder, tenantService, electionEventRepository, electionEventStateRepository);
		}

		@BeforeEach
		void setUp() {
			reset(contextHolder, tenantService);
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null election event id throws NullPointerException")
		void nullElectionEventId() {
			assertThrowsExactly(NullPointerException.class, () -> electionEventService.verifyElectionEventIdUniqueness(null));
		}

		@Test
		@DisplayName("non-UUID election event id throws FailedValidationException")
		void nonUuidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class, () -> electionEventService.verifyElectionEventIdUniqueness("not-a-uuid"));
		}

		@Test
		@DisplayName("election event id owned by another tenant throws IllegalStateException")
		void electionEventIdOwnedByAnotherTenant() {
			final Tenant currentTenant = new Tenant(CURRENT_TENANT_ID, mock(DataSource.class), mock(KeystoreRepository.class));
			final Tenant otherTenant = new Tenant(OTHER_TENANT_ID, dataSourceReturningCount(1), mock(KeystoreRepository.class));

			when(contextHolder.getValue(TENANT_ID)).thenReturn(CURRENT_TENANT_ID);
			when(tenantService.getTenants()).thenReturn(ImmutableList.of(currentTenant, otherTenant));

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> electionEventService.verifyElectionEventIdUniqueness(electionEventId));

			final String expectedMessage = "An election event with the same id already exists for another tenant. [electionEventId: %s, tenantId: %s]"
					.formatted(electionEventId, OTHER_TENANT_ID);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("election event id not owned by any other tenant does not throw")
		void electionEventIdNotOwnedByAnotherTenant() {
			final Tenant currentTenant = new Tenant(CURRENT_TENANT_ID, mock(DataSource.class), mock(KeystoreRepository.class));
			final Tenant otherTenant = new Tenant(OTHER_TENANT_ID, dataSourceReturningCount(0), mock(KeystoreRepository.class));

			when(contextHolder.getValue(TENANT_ID)).thenReturn(CURRENT_TENANT_ID);
			when(tenantService.getTenants()).thenReturn(ImmutableList.of(currentTenant, otherTenant));

			assertDoesNotThrow(() -> electionEventService.verifyElectionEventIdUniqueness(electionEventId));
		}

		@Test
		@DisplayName("only the current tenant present does not throw")
		void onlyCurrentTenantPresent() {
			final Tenant currentTenant = new Tenant(CURRENT_TENANT_ID, mock(DataSource.class), mock(KeystoreRepository.class));

			when(contextHolder.getValue(TENANT_ID)).thenReturn(CURRENT_TENANT_ID);
			when(tenantService.getTenants()).thenReturn(ImmutableList.of(currentTenant));

			assertDoesNotThrow(() -> electionEventService.verifyElectionEventIdUniqueness(electionEventId));
		}

		private DataSource dataSourceReturningCount(final int count) {
			try {
				final ResultSetMetaData metaData = mock(ResultSetMetaData.class);
				when(metaData.getColumnCount()).thenReturn(1);

				final ResultSet resultSet = mock(ResultSet.class);
				when(resultSet.getMetaData()).thenReturn(metaData);
				when(resultSet.next()).thenReturn(true, false);
				when(resultSet.getInt(1)).thenReturn(count);

				final PreparedStatement preparedStatement = mock(PreparedStatement.class);
				when(preparedStatement.executeQuery()).thenReturn(resultSet);

				final Connection connection = mock(Connection.class);
				when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);

				final DataSource dataSource = mock(DataSource.class);
				when(dataSource.getConnection()).thenReturn(connection);
				return dataSource;
			} catch (final Exception e) {
				throw new IllegalStateException("Failed to set up mocked data source.", e);
			}
		}
	}

}
