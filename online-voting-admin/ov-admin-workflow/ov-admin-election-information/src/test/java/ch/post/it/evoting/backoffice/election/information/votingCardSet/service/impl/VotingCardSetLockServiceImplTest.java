/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ChoiceCodesKeysResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.ChoiceCodesKeyGenerationService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetLockService;

/**
 * The Class VotingCardSetLockServiceImplTest.
 */
public class VotingCardSetLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetLockService classUnderTest = new VotingCardSetLockServiceImpl();

	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * The mock choice codes key generation service.
	 */
	@Mock
	private ChoiceCodesKeyGenerationService choiceCodesKeyGenerationService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock voting card sets happy path.
	 */
	@Test
	public void testLockVotingCardSetsHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		String vcsId = "1";
		String verificationCardSetId = "verCardSet1";
		List<String> verificationCardSetListToLock = Collections.singletonList(verificationCardSetId);

		Map<String, List<String>> choiceCodesGenerationKey = new HashMap<>();
		List<String> listGenerationKeys = new ArrayList<>();
		listGenerationKeys.add("gen1");
		listGenerationKeys.add("gen2");
		listGenerationKeys.add("gen3");
		listGenerationKeys.add("gen4");
		choiceCodesGenerationKey.put(verificationCardSetId, listGenerationKeys);
		Map<String, List<String>> choiceCodesDecryptionKey = new HashMap<>();
		List<String> listDecryptionKeys = new ArrayList<>();
		listDecryptionKeys.add("dec1");
		listDecryptionKeys.add("dec2");
		listDecryptionKeys.add("dec3");
		listDecryptionKeys.add("dec4");
		choiceCodesDecryptionKey.put(verificationCardSetId, listDecryptionKeys);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setVerificationCardSetId(verificationCardSetId);

		List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		ChoiceCodesKeysResponse choiceCodesKeysResponse = new ChoiceCodesKeysResponse();
		choiceCodesKeysResponse.setChoiceCodesGenerationKeys(choiceCodesGenerationKey);
		choiceCodesKeysResponse.setChoiceCodesDecryptionKeys(choiceCodesDecryptionKey);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(votingCardSet);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToLock)).thenReturn(votingCardSets);

		Mockito.when(choiceCodesKeyGenerationService.requestChoiceCodesKeyGeneration(electionEventId, verificationCardSetListToLock))
				.thenReturn(choiceCodesKeysResponse);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToLock);
		Mockito.verify(mockVotingCardSetRepository).save(votingCardSet);
		Mockito.verify(choiceCodesKeyGenerationService).requestChoiceCodesKeyGeneration(electionEventId, verificationCardSetListToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getResourceType());
		assertEquals("[\"gen1\",\"gen2\",\"gen3\",\"gen4\"]", votingCardSet.getChoiceCodesGenerationKey());
		assertEquals("[\"dec1\",\"dec2\",\"dec3\",\"dec4\"]", votingCardSet.getChoiceCodesDecryptionKey());
	}

	@Test
	public void testLockVotingCardSetsAlreadyLocked() {

		/* Preparation */
		String electionEventId = "1";
		String vcsId = "1";
		String verificationCardSetId = "verCardSet1";

		Map<String, List<String>> choiceCodesGenerationKey = new HashMap<>();
		List<String> listGenerationKeys = new ArrayList<>();
		listGenerationKeys.add("gen1");
		listGenerationKeys.add("gen2");
		listGenerationKeys.add("gen3");
		listGenerationKeys.add("gen4");
		choiceCodesGenerationKey.put(verificationCardSetId, listGenerationKeys);
		Map<String, List<String>> choiceCodesDecryptionKey = new HashMap<>();
		List<String> listDecryptionKeys = new ArrayList<>();
		listDecryptionKeys.add("dec1");
		listDecryptionKeys.add("dec2");
		listDecryptionKeys.add("dec3");
		listDecryptionKeys.add("dec4");
		choiceCodesDecryptionKey.put(verificationCardSetId, listDecryptionKeys);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setStatus(Status.LOCKED);
		votingCardSet.setVerificationCardSetId(verificationCardSetId);

		List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(votingCardSet);
		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToLock)).thenReturn(votingCardSets);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock voting card set not found.
	 */
	@Test
	public void testLockVotingCardSetNotFound() {

		/* Preparation */
		String electionEventId = "1";

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		String vcsId = "1";
		List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(null);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToLock)).thenReturn(null);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock voting card sets different election event id.
	 */
	@Test
	public void testLockVotingCardSetsDifferentElectionEventId() {

		/* Preparation */
		String electionEventId = "2";

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		String vcsId = "1";
		List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(votingCardSet);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals(vcsId, lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.votingCardSet", lockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals(null, lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock voting card sets happy path.
	 */
	@Test
	public void testUnlockVotingCardSetsHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		List<String> votingCardSetToUnlock = new ArrayList<>();
		votingCardSetToUnlock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("1");
		votingCardSet.setElectionEvent(electionEvent);

		List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetToUnlock)).thenReturn(votingCardSets);

		/* Execution */
		UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockVotingCardSets(electionEventId, votingCardSetToUnlock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne("a");
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetToUnlock);
		Mockito.verify(mockVotingCardSetRepository).save(votingCardSet);

		assertNotNull(unlockEntitiesResponse);
		assertEquals(null, unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, unlockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock voting card sets not found.
	 */
	@Test
	public void testUnlockVotingCardSetsNotFound() {

		/* Preparation */
		String electionEventId = "1";
		List<String> votingCardSetsToUnlock = new ArrayList<>();
		votingCardSetsToUnlock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("1");
		votingCardSet.setElectionEvent(electionEvent);

		List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(null);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToUnlock)).thenReturn(votingCardSets);

		/* Execution */
		UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockVotingCardSets(electionEventId, votingCardSetsToUnlock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne("a");
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToUnlock);
		Mockito.verify(mockVotingCardSetRepository).save(votingCardSet);

		assertNotNull(unlockEntitiesResponse);
		assertEquals(null, unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, unlockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock voting card sets different election event id.
	 */
	@Test
	public void testUnlockVotingCardSetsDifferentElectionEventId() {

		/* Preparation */
		String electionEventId = "2";
		List<String> votingCardSetsToUnlock = new ArrayList<String>();
		votingCardSetsToUnlock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("1");
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		/* Execution */
		UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockVotingCardSets(electionEventId, votingCardSetsToUnlock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne("a");

		assertNotNull(unlockEntitiesResponse);
		assertEquals(null, unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, unlockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", unlockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", unlockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.votingCardSet", unlockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getResourceType());
	}
}
