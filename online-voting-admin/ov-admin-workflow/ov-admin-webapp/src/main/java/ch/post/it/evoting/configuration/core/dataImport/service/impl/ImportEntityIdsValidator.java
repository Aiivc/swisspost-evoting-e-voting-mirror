/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;

/**
 * The Class ImportEntityIdsValidator.
 */
@Component
public class ImportEntityIdsValidator {

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Validate.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	public void validate(final ElectionEventImport electionEventImport, final Errors errors) {
		validateBallotEntityIds(electionEventImport, errors);
		validateContestEntityIds(electionEventImport, errors);
		validateBallotBoxEntityIds(electionEventImport, errors);
		validateVotingCardSetEntityIds(electionEventImport, errors);
		validateElectoralAuthorityEntityIds(electionEventImport, errors);
	}

	public void validateIdsForElectionEventConfig(final ElectionEventImport electionEventImport, final Errors errors) {
		validateBallotBoxEntityIdsWithoutRelations(electionEventImport, errors);

	}

	/**
	 * Validate ballot entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateBallotEntityIds(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getBallots() == null) {
			return;
		}

		final List<String> ballotIds = new ArrayList<String>();

		for (final BallotImport ballotImport : electionEventImport.getBallots()) {

			if (ballotImport.getEntityId() == null || ballotImport.getEntityId().isEmpty()) {
				errors.rejectValue("entityId", "ballot.entityId.null.or.empty");
				continue;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(ballotImport.getEntityId())) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("entityId", "ballot.entityId.contains.illegal.character");
				continue;
			}

			if (ballotIds.contains(ballotImport.getEntityId())) {
				errors.rejectValue(ballotImport.getEntityId(), "ballot.entityId.not.unique");
			} else {
				ballotIds.add(ballotImport.getEntityId());
			}

			validateBallotRelatedIds(ballotImport, electionEventImport.getContests(), errors);
		}
	}

	/**
	 * Validate ballot related ids.
	 *
	 * @param ballotImport   the ballot import
	 * @param contestImports the contest imports
	 * @param errors         the errors
	 */
	private void validateBallotRelatedIds(final BallotImport ballotImport, final List<ContestImport> contestImports, final Errors errors) {

		if (ballotImport.getContests() == null) {
			return;
		}

		boolean found = false;
		final List<String> contestIds = new ArrayList<String>();

		for (final ImportedObjectRelation importedObjectRelation : ballotImport.getContests()) {

			if (contestImports != null) {
				for (final ContestImport contestImport : contestImports) {
					if (checkBallotRelatedId(contestImport, importedObjectRelation, contestIds, errors)) {
						found = true;
					}
				}
			}

			if (!found) {
				String id = importedObjectRelation.getEntityId();
				if (id == null || id.isEmpty()) {
					id = "entityId";
				}
				errors.rejectValue(id, "ballot.related.contest.entityId.not.exist");
			}

			found = false;
		}
	}

	/**
	 * Check ballot related id.
	 *
	 * @param contestImport          the contest import
	 * @param importedObjectRelation the imported object relation
	 * @param contestIds             the contest ids
	 * @param errors                 the errors
	 * @return true, if successful
	 */
	private boolean checkBallotRelatedId(final ContestImport contestImport, final ImportedObjectRelation importedObjectRelation,
			final List<String> contestIds, final Errors errors) {

		boolean found = false;

		if (importedObjectRelation.getEntityId() == null) {
			return found;
		}

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(importedObjectRelation.getEntityId())) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue("entityId", "contest.entityId.contains.illegal.character");
			return found;
		}

		if (importedObjectRelation.getEntityId().equals(contestImport.getEntityId())) {

			found = true;

			if (contestIds.contains(importedObjectRelation.getEntityId())) {
				errors.rejectValue(importedObjectRelation.getEntityId(), "ballot.related.contest.entityId.declared.more.than.once");
			} else {
				contestIds.add(importedObjectRelation.getEntityId());
			}
		}

		return found;
	}

	/**
	 * Validate contest entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateContestEntityIds(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getContests() == null) {
			return;
		}

		final List<String> contestIds = new ArrayList<String>();

		for (final ContestImport contestImport : electionEventImport.getContests()) {

			if (contestImport.getEntityId() == null || contestImport.getEntityId().isEmpty()) {
				errors.rejectValue("entityId", "contest.entityId.null.or.empty");
				continue;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(contestImport.getEntityId())) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("entityId", "contest.entityId.contains.illegal.character");
				continue;
			}

			if (contestIds.contains(contestImport.getEntityId())) {
				errors.rejectValue(contestImport.getEntityId(), "contest.entityId.not.unique");
			} else {
				contestIds.add(contestImport.getEntityId());
			}
		}
	}

	/**
	 * Validate ballot box entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateBallotBoxEntityIds(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getBallotBoxes() == null) {
			return;
		}

		final List<String> ballotBoxIds = new ArrayList<String>();
		for (final BallotBoxImport ballotBoxImport : electionEventImport.getBallotBoxes()) {

			if (ballotBoxImport.getEntityId() == null || ballotBoxImport.getEntityId().isEmpty()) {
				errors.rejectValue("entityId", "ballotBox.entityId.null.or.empty");
				continue;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(ballotBoxImport.getEntityId())) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("entityId", "ballotBox.entityId.contains.illegal.character");
				continue;
			}

			if (ballotBoxIds.contains(ballotBoxImport.getEntityId())) {
				errors.rejectValue(ballotBoxImport.getEntityId(), "ballotBox.entityId.not.unique");
			} else {
				ballotBoxIds.add(ballotBoxImport.getEntityId());
			}

			validateBallotBoxRelatedIds(ballotBoxImport, electionEventImport.getBallots(), electionEventImport.getElectoralAuthorities(), errors);
		}
	}

	/**
	 * Validate ballot box entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateBallotBoxEntityIdsWithoutRelations(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getBallotBoxes() == null) {
			return;
		}

		final List<String> ballotBoxIds = new ArrayList<String>();
		for (final BallotBoxImport ballotBoxImport : electionEventImport.getBallotBoxes()) {

			if (ballotBoxImport.getEntityId() == null || ballotBoxImport.getEntityId().isEmpty()) {
				errors.rejectValue("entityId", "ballotBox.entityId.null.or.empty");
				continue;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(ballotBoxImport.getEntityId())) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("entityId", "ballotBox.entityId.contains.illegal.character");
				continue;
			}

			if (ballotBoxIds.contains(ballotBoxImport.getEntityId())) {
				errors.rejectValue(ballotBoxImport.getEntityId(), "ballotBox.entityId.not.unique");
			} else {
				ballotBoxIds.add(ballotBoxImport.getEntityId());
			}
		}
	}

	/**
	 * Validate ballot box related ids.
	 *
	 * @param ballotBoxImport           the ballot box import
	 * @param ballotImports             the ballot imports
	 * @param electoralAuthorityImports the electoral authority imports
	 * @param errors                    the errors
	 */
	private void validateBallotBoxRelatedIds(final BallotBoxImport ballotBoxImport, final List<BallotImport> ballotImports,
			final List<ElectoralAuthorityImport> electoralAuthorityImports, final Errors errors) {

		checkBallotBoxRelatedBallotIds(ballotBoxImport, ballotImports, errors);
		checkBallotBoxRelatedElectoralAuthorityIds(ballotBoxImport, electoralAuthorityImports, errors);
	}

	/**
	 * Check ballot box related ballot ids.
	 *
	 * @param ballotBoxImport the ballot box import
	 * @param ballotImports   the ballot imports
	 * @param errors          the errors
	 */
	private void checkBallotBoxRelatedBallotIds(final BallotBoxImport ballotBoxImport, final List<BallotImport> ballotImports, final Errors errors) {

		boolean ballotfound = false;

		if (ballotBoxImport.getBallot() != null) {

			if (ballotImports != null) {
				for (final BallotImport ballotImport : ballotImports) {

					if (ballotBoxImport.getBallot().getEntityId() == null) {
						continue;
					}

					if (ballotBoxImport.getBallot().getEntityId().equals(ballotImport.getEntityId())) {
						ballotfound = true;
					}
				}
			}

			if (!ballotfound) {
				errors.rejectValue(ballotBoxImport.getBallot().getEntityId(), "ballotBox.related.ballot.entityId.not.exist");
			}
		}
	}

	/**
	 * Check ballot box related electoral authority ids.
	 *
	 * @param ballotBoxImport           the ballot box import
	 * @param electoralAuthorityImports the electoral authority imports
	 * @param errors                    the errors
	 */
	private void checkBallotBoxRelatedElectoralAuthorityIds(final BallotBoxImport ballotBoxImport,
			final List<ElectoralAuthorityImport> electoralAuthorityImports, final Errors errors) {

		boolean electoralAuthorityfound = false;

		if (ballotBoxImport.getElectoralAuthority() != null) {

			if (electoralAuthorityImports != null) {
				for (final ElectoralAuthorityImport electoralAuthorityImport : electoralAuthorityImports) {

					if (ballotBoxImport.getElectoralAuthority().getEntityId() == null) {
						continue;
					}

					if (fieldStrictnessValidator.fieldContainsIllegalCharacter(ballotBoxImport.getElectoralAuthority().getEntityId())) {
						LogUtil.error("Field contains illegal character.");
						errors.rejectValue("entityId", "electoralAuthority.entityId.contains.illegal.character");
						continue;
					}

					if (ballotBoxImport.getElectoralAuthority().getEntityId().equals(electoralAuthorityImport.getEntityId())) {
						electoralAuthorityfound = true;
					}
				}
			}

			if (!electoralAuthorityfound) {
				errors.rejectValue(ballotBoxImport.getElectoralAuthority().getEntityId(), "ballotBox.related.electoralAuthority.entityId.not.exist");
			}
		}
	}

	/**
	 * Validate voting card set entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateVotingCardSetEntityIds(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getVotingCardSets() == null) {
			return;
		}

		final List<String> vcsIds = new ArrayList<String>();

		for (final VotingCardSetImport votingCardSetImport : electionEventImport.getVotingCardSets()) {

			if (votingCardSetImport.getEntityId() == null || votingCardSetImport.getEntityId().isEmpty()) {
				errors.rejectValue("entityId", "votingCardSet.entityId.null.or.empty");
				continue;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(votingCardSetImport.getEntityId())) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("entityId", "votingCardSet.entityId.contains.illegal.character");
				continue;
			}

			if (vcsIds.contains(votingCardSetImport.getEntityId())) {
				errors.rejectValue("entityId", "votingCardSet.entityId.not.unique");
			} else {
				vcsIds.add(votingCardSetImport.getEntityId());
			}

			validateVotingCardSetRelatedIds(votingCardSetImport, electionEventImport.getBallotBoxes(), errors);
		}
	}

	/**
	 * Validate voting card set related ids.
	 *
	 * @param votingCardSetImport the voting card set import
	 * @param ballotBoxImports    the ballot box imports
	 * @param errors              the errors
	 */
	private void validateVotingCardSetRelatedIds(final VotingCardSetImport votingCardSetImport, final List<BallotBoxImport> ballotBoxImports,
			final Errors errors) {

		boolean found = false;

		if (votingCardSetImport.getBallotBox() != null) {

			if (ballotBoxImports != null) {
				for (final BallotBoxImport ballotBoxImport : ballotBoxImports) {

					if (votingCardSetImport.getBallotBox().getEntityId() == null) {
						continue;
					}

					if (fieldStrictnessValidator.fieldContainsIllegalCharacter(votingCardSetImport.getBallotBox().getEntityId())) {
						LogUtil.error("Field contains illegal character.");
						errors.rejectValue("entityId", "ballotBox.entityId.contains.illegal.character");
						continue;
					}

					if (votingCardSetImport.getBallotBox().getEntityId().equals(ballotBoxImport.getEntityId())) {
						found = true;
					}
				}
			}

			if (!found) {
				errors.rejectValue(votingCardSetImport.getBallotBox().getEntityId(), "votingCardSet.related.ballotBox.entityId.not.exist");
			}
		}
	}

	/**
	 * Validate electoral authority entity ids.
	 *
	 * @param electionEventImport the election event import
	 * @param errors              the errors
	 */
	private void validateElectoralAuthorityEntityIds(final ElectionEventImport electionEventImport, final Errors errors) {

		if (electionEventImport.getElectoralAuthorities() == null) {
			return;
		}

		final List<String> electoralAuthoritiesIds = new ArrayList<String>();

		for (final ElectoralAuthorityImport electoralAuthorityImport : electionEventImport.getElectoralAuthorities()) {

			if (electoralAuthorityImport.getEntityId() == null || electoralAuthorityImport.getEntityId().isEmpty()) {
				errors.rejectValue("entityId", "electoralAuthority.entityId.null.or.empty");
				continue;
			}

			if (fieldStrictnessValidator.fieldContainsIllegalCharacter(electoralAuthorityImport.getEntityId())) {
				LogUtil.error("Field contains illegal character.");
				errors.rejectValue("entityId", "electoralAuthority.entityId.contains.illegal.character");
				continue;
			}

			if (electoralAuthoritiesIds.contains(electoralAuthorityImport.getEntityId())) {
				errors.rejectValue("entityId", "electoralAuthority.entityId.not.unique");
			} else {
				electoralAuthoritiesIds.add(electoralAuthorityImport.getEntityId());
			}
		}
	}
}
