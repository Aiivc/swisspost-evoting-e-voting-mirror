/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.infrastructure.persistence;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.commons.infrastructure.persistence.BaseRepositoryImplTest;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextRepository;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;

@RunWith(MockitoJUnitRunner.class)
public class ElectionEventContextRepositoryImplTest extends BaseRepositoryImplTest<ElectionEventContextEntity, Integer> {

	@InjectMocks
	private static final ElectionEventContextRepository electionEventContextRepository = new ElectionEventContextRepositoryImpl();
	private final String electionEventId = "e3e3c2fd8a16489291c5c24e7b74b26e";
	@Mock
	private TypedQuery<ElectionEventContextEntity> queryMock;

	public ElectionEventContextRepositoryImplTest() throws InstantiationException, IllegalAccessException {
		super(ElectionEventContextEntity.class, electionEventContextRepository.getClass());
	}

	@Test
	public void testFindByElectionEventId() throws ResourceNotFoundException {
		final byte[] bytes = {};
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, bytes);
		final ElectionEventContextEntity electionEventContextEntity = new ElectionEventContextEntity(electionEventEntity, bytes, bytes, bytes, bytes,
				bytes, LocalDateTime.now(), LocalDateTime.now());
		when(entityManagerMock.createQuery(anyString(), eq(ElectionEventContextEntity.class))).thenReturn(queryMock);
		when(queryMock.getSingleResult()).thenReturn(electionEventContextEntity);

		assertNotNull(electionEventContextRepository.findByElectionEvent(electionEventEntity));
	}

	@Test
	public void testFindByTenantIdElectionEventIdVerificationCardIdNotFound() throws ResourceNotFoundException {
		when(entityManagerMock.createQuery(anyString(), eq(ElectionEventContextEntity.class))).thenReturn(queryMock);
		when(queryMock.getSingleResult()).thenThrow(new NoResultException());

		expectedException.expect(ResourceNotFoundException.class);

		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, new byte[] {});
		assertNotNull(electionEventContextRepository.findByElectionEvent(electionEventEntity));
	}
}
