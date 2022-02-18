/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Class BallotTranslatorTest.
 */
public class BallotTranslatorTest {

	/**
	 * The class under test.
	 */
	private BallotTranslator classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new BallotTranslator();
	}

	/**
	 * Test translate happy path happy path.
	 */
	@Test
	public void testCanTranslateHappyPathHappyPath() {

		/* Preparation */
		Ballot ballot = new Ballot();

		/* Execution */
		assertTrue(classUnderTest.canTranslate(ballot));
	}

	/**
	 * Test translate not supported.
	 */
	@Test
	public void testCanTranslateNotSupported() {

		/* Preparation */
		Contest contest = new Contest();

		/* Execution */
		assertFalse(classUnderTest.canTranslate(contest));
	}

	/**
	 * Test translate happy path.
	 */
	@Test
	public void testTranslateHappyPath() {
		/* Preparation */
		Ballot ballot = new Ballot();

		/* Execution */
		Ballot translated = (Ballot) classUnderTest.translate(ballot, Locale.UK);
		assertNotNull(translated);
	}

	/**
	 * Test translate not supported.
	 */
	@Test(expected = TranslationException.class)
	public void testTranslateNotSupported() {
		/* Preparation */
		Contest contest = new Contest();

		/* Execution */
		classUnderTest.translate(contest, Locale.UK);
	}

}
