/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import static junit.framework.TestCase.assertFalse;
import static org.junit.Assert.assertEquals;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.contest.ContestTranslationKey;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;

@RunWith(MockitoJUnitRunner.class)
public class ContestTranslatorTest {

	@InjectMocks
	private final ContestTranslator classUnderTest = new ContestTranslator();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;

	/**
	 * Test translate not supported.
	 */
	@Test
	public void testCanTranslateNotSupported() {

		/* Preparation */
		final Ballot ballot = new Ballot();

		/* Execution */
		assertFalse(classUnderTest.canTranslate(ballot));
	}

	/**
	 * Test translate not supported.
	 */
	@Test(expected = TranslationException.class)
	public void testTranslateNotSupported() {
		/* Preparation */
		final Ballot ballot = new Ballot();

		/* Execution */
		classUnderTest.translate(ballot, Locale.UK);
	}

	@Test
	public void testTranslateDefaultLocale() {

		/* Preparation */
		final Locale locale = Locale.UK;
		final Contest contest = prepareContest();

		Mockito.when(mockLocaleService.getCurrentTranslationLocale()).thenReturn(Locale.UK);

		/* Execution */
		final Contest translatedContest = (Contest) classUnderTest.translate(contest, locale);

		/* Verification */
		assertEquals(locale.toLanguageTag(), translatedContest.getLanguageTag());
		assertEquals(contest.getId(), translatedContest.getId());
		assertEquals(contest.getTitle(), translatedContest.getTitle());
		assertEquals(contest.getDescription(), translatedContest.getDescription());
		assertEquals(contest.getExplanationText(), translatedContest.getExplanationText());
	}

	@Test
	public void testTranslate() {

		/* Preparation */
		final Locale locale = new Locale("fr", "CH");
		final Contest contest = prepareContest();

		Mockito.when(mockLocaleService.getCurrentTranslationLocale()).thenReturn(Locale.UK);

		/* Execution */
		final Contest translatedContest = (Contest) classUnderTest.translate(contest, locale);

		/* Verification */
		assertEquals(locale.toLanguageTag(), translatedContest.getLanguageTag());
		assertEquals(contest.getId(), translatedContest.getId());
		assertEquals("title FR", translatedContest.getTitle());
		assertEquals("Description FR", translatedContest.getDescription());
		assertEquals("Explanation FR", translatedContest.getExplanationText());
	}

	@Test
	public void testTranslateContestToNonExistingLanguage() {

		/* Preparation */
		final Locale locale = new Locale("de", "CH");
		final Contest contest = prepareContest();

		Mockito.when(mockLocaleService.getCurrentTranslationLocale()).thenReturn(Locale.UK);

		/* Execution */
		final Contest translatedContest = (Contest) classUnderTest.translate(contest, locale);

		/* Verification */
		assertEquals(null, translatedContest);
	}

	private Contest prepareContest() {

		final Contest contest = new Contest();
		contest.setId("87dd8641a7c746a68768e58b62d31c71");
		contest.setTitle("defaultTitle");
		contest.setDescription("defaultDescription");
		contest.setExplanationText("defaultExplanationText");
		contest.setLanguageTag(Locale.UK.toLanguageTag());

		contest.addContestTranslations(prepareContestTranslations());

		return contest;
	}

	private Set<ContestTranslation> prepareContestTranslations() {
		final Set<ContestTranslation> result = new HashSet<>();

		final ContestTranslation translation1 = new ContestTranslation();
		translation1.setId("1");
		translation1.setLocaleTag("fr-CH");
		translation1.setObjectId("26d0d77f147c4620b9264977feb868f7");
		translation1.setTranslationKey("contest.text");
		translation1.setTranslationValue("dd-nb-fr");

		final ContestTranslation translation2 = new ContestTranslation();
		translation2.setId("2");
		translation2.setLocaleTag("fr-CH");
		translation2.setObjectId("9b9434cd5d5e43bab2b9e064aa0d12e0");
		translation2.setTranslationKey("contest.text");
		translation2.setTranslationValue("dd-nb1-fr");

		final ContestTranslation translation3 = new ContestTranslation();
		translation3.setId("3");
		translation3.setLocaleTag("fr-CH");
		translation3.setObjectId("cf2a9da6b424478fa5e535b0174c5e26");
		translation3.setTranslationKey("contest.text");
		translation3.setTranslationValue("dd-nb2-fr");

		final ContestTranslation translation4 = new ContestTranslation();
		translation4.setId("4");
		translation4.setLocaleTag("fr-CH");
		translation4.setObjectId("87dd8641a7c746a68768e58b62d31c71");
		translation4.setTranslationKey(ContestTranslationKey.TITLE.getTranslationKey());
		translation4.setTranslationValue("title FR");

		final ContestTranslation translation5 = new ContestTranslation();
		translation5.setId("5");
		translation5.setLocaleTag("fr-CH");
		translation5.setObjectId("87dd8641a7c746a68768e58b62d31c71");
		translation5.setTranslationKey(ContestTranslationKey.DESCRIPTION.getTranslationKey());
		translation5.setTranslationValue("Description FR");

		final ContestTranslation translation6 = new ContestTranslation();
		translation6.setId("6");
		translation6.setLocaleTag("fr-CH");
		translation6.setObjectId("87dd8641a7c746a68768e58b62d31c71");
		translation6.setTranslationKey(ContestTranslationKey.EXPLANATION_TEXT.getTranslationKey());
		translation6.setTranslationValue("Explanation FR");

		final ContestTranslation translation7 = new ContestTranslation();
		translation7.setId("7");
		translation7.setLocaleTag("de-CH");
		translation7.setObjectId("26d0d77f147c4620b9264977feb868f7");
		translation7.setTranslationKey("contest.text");
		translation7.setTranslationValue("dd-nb-de");

		result.add(translation1);
		result.add(translation2);
		result.add(translation3);
		result.add(translation4);
		result.add(translation5);
		result.add(translation6);
		result.add(translation7);

		return result;
	}
}
