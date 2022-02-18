/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import static org.junit.Assert.assertEquals;

import java.util.Iterator;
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

import ch.post.it.evoting.backoffice.election.information.commons.translation.TranslationService;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translator;
import ch.post.it.evoting.backoffice.election.information.commons.translation.exception.TranslationException;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Class TranslationServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class TranslationServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final TranslationService classUnderTest = new TranslationServiceImpl();

	/**
	 * The mocked translators.
	 */
	@Mock
	private List<Translator> mockedTranslators;

	/**
	 * The mocked translator.
	 */
	@Mock
	private Translator mockedTranslator;

	/**
	 * The mocked iterator.
	 */
	@Mock
	private Iterator<Translator> mockedIterator;

	/**
	 * The mock locale iterator.
	 */
	@Mock
	private Iterator<Locale> mockLocaleIterator;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test translate happy path1.
	 */
	@Test
	public void testTranslateHappyPath1() {

		/* Preparation */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEvent result = null;

		final ElectionEvent translatedElectionEvent = new ElectionEvent();
		translatedElectionEvent.setId("1");
		translatedElectionEvent.setTitle("Title to en-US");
		translatedElectionEvent.setDescription("Description to en-US");

		/* Expectations */
		Mockito.when(mockedTranslators.iterator()).thenReturn(mockedIterator);

		Mockito.when(mockedIterator.hasNext()).thenReturn(true, false);
		Mockito.when(mockedIterator.next()).thenReturn(mockedTranslator);

		Mockito.when(mockedTranslator.canTranslate(electionEvent)).thenReturn(true);

		Mockito.when(mockedTranslator.translate(electionEvent, Locale.US)).thenReturn(translatedElectionEvent);

		/* Execution */
		result = (ElectionEvent) classUnderTest.translate(electionEvent, Locale.US);

		assertEquals("1", result.getId());
		assertEquals("Title to en-US", result.getTitle());
		assertEquals("Description to en-US", result.getDescription());

		/* Verify */
		Mockito.verify(mockedTranslators).iterator();
		Mockito.verify(mockedIterator, Mockito.times(1)).hasNext();
		Mockito.verify(mockedIterator).next();
		Mockito.verify(mockedTranslator).canTranslate(electionEvent);
		Mockito.verify(mockedTranslator).translate(electionEvent, Locale.US);
	}

	/**
	 * Test translate cannot translate1.
	 */
	@Test
	public void testTranslateCannotTranslate1() {

		/* Preparation */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEvent result = null;

		final ElectionEvent translatedElectionEvent = new ElectionEvent();
		translatedElectionEvent.setId("1");
		translatedElectionEvent.setTitle("Title to en-US");
		translatedElectionEvent.setDescription("Description to en-US");

		/* Expectations */
		Mockito.when(mockedTranslators.iterator()).thenReturn(mockedIterator);

		Mockito.when(mockedIterator.hasNext()).thenReturn(true, false);
		Mockito.when(mockedIterator.next()).thenReturn(mockedTranslator);

		Mockito.when(mockedTranslator.canTranslate(electionEvent)).thenReturn(false);

		/* Execution */
		result = (ElectionEvent) classUnderTest.translate(electionEvent, Locale.US);

		assertEquals("1", result.getId());
		assertEquals(null, result.getTitle());
		assertEquals(null, result.getDescription());

		/* Verify */
		Mockito.verify(mockedTranslators).iterator();
		Mockito.verify(mockedIterator, Mockito.times(2)).hasNext();
		Mockito.verify(mockedIterator).next();
		Mockito.verify(mockedTranslator).canTranslate(electionEvent);
	}

	/**
	 * Test translate cannot translate2.
	 */
	@Test(expected = TranslationException.class)
	public void testTranslateCannotTranslate2() {

		/* Preparation */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEvent result = null;

		final ElectionEvent translatedElectionEvent = new ElectionEvent();
		translatedElectionEvent.setId("1");
		translatedElectionEvent.setTitle("Title to en-US");
		translatedElectionEvent.setDescription("Description to en-US");

		/* Expectations */
		Mockito.when(mockedTranslators.iterator()).thenReturn(mockedIterator);

		Mockito.when(mockedIterator.hasNext()).thenReturn(true, false);
		Mockito.when(mockedIterator.next()).thenReturn(mockedTranslator);

		Mockito.when(mockedTranslator.canTranslate(electionEvent)).thenReturn(true);

		Mockito.when(mockedTranslator.translate(electionEvent, Locale.US)).thenThrow(new TranslationException("Error"));

		/* Execution */
		result = (ElectionEvent) classUnderTest.translate(electionEvent, Locale.US);

		assertEquals("1", result.getId());
		assertEquals("Title to en-US", result.getTitle());
		assertEquals("Description to en-US", result.getDescription());

		/* Verify */
		Mockito.verify(mockedTranslators).iterator();
		Mockito.verify(mockedIterator, Mockito.times(2)).hasNext();
		Mockito.verify(mockedIterator).next();
		Mockito.verify(mockedTranslator).canTranslate(electionEvent);
		Mockito.verify(mockedTranslator).translate(electionEvent, Locale.US);
	}
}
