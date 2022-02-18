/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventTranslation;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventTranslationRepository;

/**
 * The Class ElectionEventTranslatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventTranslatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventTranslator classUnderTest = new ElectionEventTranslator();

	/**
	 * The mocked ev translation repository.
	 */
	@Mock
	private ElectionEventTranslationRepository mockedEvTranslationRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test can translate happy path1.
	 */
	@Test
	public void testCanTranslateHappyPath1() {
		assertEquals(true, classUnderTest.canTranslate(new ElectionEvent()));
	}

	/**
	 * Test cannot translate1.
	 */
	@Test
	public void testCannotTranslate1() {
		assertEquals(false, classUnderTest.canTranslate(new Ballot()));
	}

	/**
	 * Test can translate null.
	 */
	@Test
	public void testCanTranslateNull() {
		assertEquals(false, classUnderTest.canTranslate(null));
	}

	/**
	 * Test translate happy path1.
	 */
	@Test
	public void testTranslateHappyPath1() {

		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<ElectionEventTranslation> testTraslations = getTestTraslations(electionEvent);

		/* Expectations */
		Mockito.when(mockedEvTranslationRepository.findByElectionEventAndLocaleIgnoreCase(electionEvent, Locale.US.toLanguageTag()))
				.thenReturn(testTraslations);

		/* Execution */
		electionEvent = (ElectionEvent) classUnderTest.translate(electionEvent, Locale.US);

		assertEquals("Title to en-US", electionEvent.getTitle());
		assertEquals("Description to en-US", electionEvent.getDescription());

		/* Verify */
		Mockito.verify(mockedEvTranslationRepository, Mockito.times(1))
				.findByElectionEventAndLocaleIgnoreCase(electionEvent, Locale.US.toLanguageTag());
	}

	/**
	 * Test translation not found.
	 */
	@Test(expected = TranslationException.class)
	public void testTranslationNotFound1() {

		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<ElectionEventTranslation> emptyTraslations = new ArrayList<ElectionEventTranslation>();

		/* Expectations */
		Mockito.when(mockedEvTranslationRepository.findByElectionEventAndLocaleIgnoreCase(electionEvent, Locale.CHINESE.toLanguageTag()))
				.thenReturn(emptyTraslations);

		/* Execution */
		electionEvent = (ElectionEvent) classUnderTest.translate(electionEvent, Locale.CHINESE);
		fail("My method didn't throw when I expected it to");

		/* Verify */
		Mockito.verify(mockedEvTranslationRepository, Mockito.times(1))
				.findByElectionEventAndLocaleIgnoreCase(electionEvent, Locale.CHINESE.toLanguageTag());
	}

	/**
	 * Test translation not found2.
	 */
	@Test(expected = TranslationException.class)
	public void testTranslationNotFound2() {

		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<ElectionEventTranslation> emptyTraslations = null;

		/* Expectations */
		Mockito.when(mockedEvTranslationRepository.findByElectionEventAndLocaleIgnoreCase(electionEvent, Locale.CHINESE.toLanguageTag()))
				.thenReturn(emptyTraslations);

		/* Execution */
		electionEvent = (ElectionEvent) classUnderTest.translate(electionEvent, Locale.CHINESE);
		fail("My method didn't throw when I expected it to");

		/* Verify */
		Mockito.verify(mockedEvTranslationRepository, Mockito.times(1))
				.findByElectionEventAndLocaleIgnoreCase(electionEvent, Locale.CHINESE.toLanguageTag());
	}

	/**
	 * Test translation invalid instance.
	 */
	@Test(expected = TranslationException.class)
	public void testTranslationInvalidInstance() {

		/* Preparation */
		final TestTranslatable wrongTranslatable = new TestTranslatable();

		/* Execution */
		classUnderTest.translate(wrongTranslatable, Locale.US);
		fail("My method didn't throw when I expected it to");
	}

	/**
	 * Gets the test traslations.
	 *
	 * @param electionEvent the election event
	 * @return the test traslations
	 */
	private List<ElectionEventTranslation> getTestTraslations(final ElectionEvent electionEvent) {
		final List<ElectionEventTranslation> electionEventTranslation = new ArrayList<ElectionEventTranslation>();

		final ElectionEventTranslation electionEventTranslation1 = new ElectionEventTranslation();
		electionEventTranslation1.setId("1");
		electionEventTranslation1.setElectionEvent(electionEvent);
		electionEventTranslation1.setKey("election.event.title");
		electionEventTranslation1.setLocale("en-US");
		electionEventTranslation1.setText("Title to en-US");

		final ElectionEventTranslation electionEventTranslation2 = new ElectionEventTranslation();
		electionEventTranslation2.setId("1");
		electionEventTranslation2.setElectionEvent(electionEvent);
		electionEventTranslation2.setKey("election.event.description");
		electionEventTranslation2.setLocale("en-US");
		electionEventTranslation2.setText("Description to en-US");

		electionEventTranslation.add(electionEventTranslation1);
		electionEventTranslation.add(electionEventTranslation2);
		return electionEventTranslation;
	}

	/**
	 * The Class TestTranslatable.
	 */
	private class TestTranslatable implements Translatable {

		/*
		 * (non-Javadoc)
		 *
		 * @see ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable#
		 * getLanguageTag()
		 */
		@Override
		public String getLanguageTag() {
			// TODO Auto-generated method stub
			return null;
		}

		/*
		 * (non-Javadoc)
		 *
		 * @see ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable#
		 * setLanguageTag(java.lang.String)
		 */
		@Override
		public void setLanguageTag(final String languageTag) {
			// TODO Auto-generated method stub

		}
		// Just for test
	}
}
