/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.domain;

import java.util.List;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;

public sealed interface AnswerType permits StandardAnswerTypeAdapter, TiebreakAnswerTypeAdapter {

	boolean isBlankAnswer();

	String getAnswerIdentification();

	List<AnswerInformationType> getAnswerInfo();
}
