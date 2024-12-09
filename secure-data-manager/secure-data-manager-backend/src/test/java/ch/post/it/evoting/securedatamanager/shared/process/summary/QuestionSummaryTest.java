/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

class QuestionSummaryTest {

	private String questionNumber;
	private ImmutableList<Description> questionInfo;
	private ImmutableList<AnswerSummary> answers;

	@BeforeEach
	void setUp() {
		final SummaryGenerator summaryGenerator = new SummaryGenerator();
		final QuestionSummary questionSummary = summaryGenerator.generateQuestionSummary();
		questionNumber = questionSummary.questionNumber();
		questionInfo = questionSummary.questionInfo();
		answers = questionSummary.answers();
	}

	@Test
	@DisplayName("should create instance with valid inputs")
	void shouldCreateInstanceWithValidInputs() {
		assertDoesNotThrow(() -> new QuestionSummary(questionNumber, questionInfo, answers));
	}

	@Test
	@DisplayName("should throw exception when questionNumber is blank")
	void shouldThrowExceptionWhenQuestionNumberIsBlank() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new QuestionSummary(" ", questionInfo, answers));

		final String expected = "String to validate must not be blank.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("should throw exception when questionInfo is null")
	void shouldThrowExceptionWhenQuestionInfoIsNull() {
		assertThrows(NullPointerException.class, () -> new QuestionSummary(questionNumber, null, answers));
	}

	@Test
	@DisplayName("should throw exception when answers is null")
	void shouldThrowExceptionWhenAnswersIsNull() {
		assertThrows(NullPointerException.class, () -> new QuestionSummary(questionNumber, questionInfo, null));
	}
}