/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;

/**
 * The Class ImportEntityIdsValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ImportEntityIdsValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ImportEntityIdsValidator classUnderTest = new ImportEntityIdsValidator();

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * Test validate happy path.
	 */
	@Test
	public void testValidateHappyPath() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();
		final ElectionEventImport electionEventImport = prepareElectionEventImport();

		/* Execution */
		classUnderTest.validate(electionEventImport, errorsHolder);

		/* Verification */
		assertEquals(0, errorsHolder.getAllErrors().size());
	}

	/**
	 * Test validate ballots null.
	 */
	@Test
	public void testValidateBallotsNull() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();
		final ElectionEventImport electionEventImport = prepareElectionEventImport();

		electionEventImport.setBallots(null);

		/* Execution */
		classUnderTest.validate(electionEventImport, errorsHolder);

		/* Verification */
		assertEquals(1, errorsHolder.getAllErrors().size());
		assertEquals("ballotBox.related.ballot.entityId.not.exist", errorsHolder.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate contests null.
	 */
	@Test
	public void testValidateContestsNull() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();
		final ElectionEventImport electionEventImport = prepareElectionEventImport();

		electionEventImport.setContests(null);

		/* Execution */
		classUnderTest.validate(electionEventImport, errorsHolder);

		/* Verification */
		assertEquals(1, errorsHolder.getAllErrors().size());
		assertEquals("ballot.related.contest.entityId.not.exist", errorsHolder.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate ballot box null.
	 */
	@Test
	public void testValidateBallotBoxNull() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();
		final ElectionEventImport electionEventImport = prepareElectionEventImport();

		electionEventImport.setBallotBoxes(null);

		/* Execution */
		classUnderTest.validate(electionEventImport, errorsHolder);

		/* Verification */
		assertEquals(1, errorsHolder.getAllErrors().size());
		assertEquals("votingCardSet.related.ballotBox.entityId.not.exist", errorsHolder.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate voting card set null.
	 */
	@Test
	public void testValidateVotingCardSetNull() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();
		final ElectionEventImport electionEventImport = prepareElectionEventImport();

		electionEventImport.setVotingCardSets(null);

		/* Execution */
		classUnderTest.validate(electionEventImport, errorsHolder);

		/* Verification */
		assertEquals(0, errorsHolder.getAllErrors().size());
	}

	/**
	 * Test validate illegal characters.
	 */
	@Test
	public void testValidateIllegalCharacters() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();
		final ElectionEventImport electionEventImport = prepareElectionEventImport();

		/* Expectations */
		Mockito.when(mockFieldStrictnessValidator.fieldContainsIllegalCharacter(Mockito.anyString())).thenReturn(true);

		/* Execution */
		classUnderTest.validate(electionEventImport, errorsHolder);

		/* Verification */
		assertEquals(5, errorsHolder.getAllErrors().size());
		assertEquals("ballot.entityId.contains.illegal.character", errorsHolder.getFieldErrors().get(0).getCode());
		assertEquals("contest.entityId.contains.illegal.character", errorsHolder.getFieldErrors().get(1).getCode());
		assertEquals("ballotBox.entityId.contains.illegal.character", errorsHolder.getFieldErrors().get(2).getCode());
		assertEquals("votingCardSet.entityId.contains.illegal.character", errorsHolder.getFieldErrors().get(3).getCode());
		assertEquals("electoralAuthority.entityId.contains.illegal.character", errorsHolder.getFieldErrors().get(4).getCode());
	}

	/**
	 * Prepare election event import.
	 *
	 * @return the election event import
	 */
	private ElectionEventImport prepareElectionEventImport() {

		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setAlias("alias");
		electionEventImport.setDateFrom("12/12/2012 12:12");
		electionEventImport.setDateTo("12/12/2013 12:12");
		electionEventImport.setDescription("description");
		electionEventImport.setTimeZone("timezone");
		electionEventImport.setTitle("title");

		final List<BallotImport> ballots = new ArrayList<>();
		final BallotImport ballotImport = new BallotImport();
		ballotImport.setAlias("alias");
		ballotImport.setDescription("description");
		ballotImport.setEntityId("bid1");
		ballotImport.setTitle("title");
		final List<ImportedObjectRelation> relC1s = new ArrayList<ImportedObjectRelation>();
		final ImportedObjectRelation c1 = new ImportedObjectRelation();
		c1.setEntityId("vid1");
		relC1s.add(c1);
		ballotImport.setContests(relC1s);
		ballots.add(ballotImport);
		electionEventImport.setBallots(ballots);

		final List<ContestImport> contests = new ArrayList<>();
		final ContestImport contestImport = new ContestImport();
		contestImport.setAlias("alias");
		contestImport.setDescription("description");
		contestImport.setEntityId("vid1");
		contestImport.setExplanationText("ExplText");
		contestImport.setTitle("title");
		contests.add(contestImport);
		electionEventImport.setContests(contests);

		final List<BallotBoxImport> ballotBoxes = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setAlias("alias");
		ballotBoxImport.setDateFrom("12/12/2012 12:12");
		ballotBoxImport.setDateTo("12/12/2013 12:12");
		ballotBoxImport.setDescription("description");
		ballotBoxImport.setEntityId("bbid1");
		ballotBoxImport.setTimeZone("timezone");
		ballotBoxImport.setTitle("title");
		final ImportedObjectRelation b1 = new ImportedObjectRelation();
		b1.setEntityId("bid1");
		final ImportedObjectRelation ea1 = new ImportedObjectRelation();
		ea1.setEntityId("eaid1");
		ballotBoxImport.setBallot(b1);
		ballotBoxImport.setElectoralAuthority(ea1);
		ballotBoxes.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxes);

		final List<VotingCardSetImport> votingCardSets = new ArrayList<>();
		final VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setAlias("alias");
		votingCardSetImport.setDescription("description");
		votingCardSetImport.setEntityId("vcid1");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("3");
		votingCardSetImport.setTitle("title");
		final ImportedObjectRelation bb1 = new ImportedObjectRelation();
		bb1.setEntityId("bbid1");
		votingCardSetImport.setBallotBox(bb1);
		votingCardSets.add(votingCardSetImport);
		electionEventImport.setVotingCardSets(votingCardSets);

		final List<ElectoralAuthorityImport> electoralAuthorities = new ArrayList<>();
		final ElectoralAuthorityImport electoralAuthorityImport = new ElectoralAuthorityImport();
		electoralAuthorityImport.setAlias("alias");
		electoralAuthorityImport.setDescription("description");
		electoralAuthorityImport.setEntityId("eaid1");
		electoralAuthorityImport.setMinimumThreshold("2");
		electoralAuthorityImport.setTitle("title");
		electoralAuthorities.add(electoralAuthorityImport);
		electionEventImport.setElectoralAuthorities(electoralAuthorities);

		return electionEventImport;
	}
}
