/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import java.util.Locale;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translator;
import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;

/**
 * The Class BallotTranslator.
 */
@Component
public class BallotTranslator implements Translator {

	/**
	 * Translates a translatable object.
	 *
	 * @param <T>          the generic type
	 * @param translatable the translatable
	 * @param locale       the locale
	 * @return the translatable translated
	 */
	@Override
	public <T extends Translatable> Translatable translate(final T translatable, final Locale locale) {

		if (!(translatable instanceof Ballot)) {
			throw new TranslationException("Cannot translate an instance of " + translatable.getClass());
		}

		final Ballot ballot = (Ballot) translatable;
		final Ballot translatedBallot = new Ballot();

		/*
		 * TODO: When real translation implemented take them from DB - Now just copy
		 */
		translatedBallot.setId(ballot.getId());
		translatedBallot.setTitle(ballot.getTitle());
		translatedBallot.setDescription(ballot.getDescription());
		translatedBallot.setElectionEvent(ballot.getElectionEvent());
		translatedBallot.setContestsBallots(ballot.getContestsBallots());
		translatedBallot.setStatus(ballot.getStatus());

		return translatedBallot;
	}

	/**
	 * Can translate.
	 *
	 * @param translatable the translatable
	 * @return true, if successful
	 */
	@Override
	public boolean canTranslate(final Translatable translatable) {

		boolean canTranslate = false;

		if (translatable != null && Ballot.class.equals(translatable.getClass())) {
			canTranslate = true;
		}

		return canTranslate;
	}

}
