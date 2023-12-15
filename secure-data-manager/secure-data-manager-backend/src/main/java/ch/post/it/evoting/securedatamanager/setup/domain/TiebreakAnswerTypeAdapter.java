/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.domain;

import java.util.List;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;

/**
 * Adapter for {@link TiebreakAnswerType}.
 */
public final class TiebreakAnswerTypeAdapter implements AnswerType {

	final TiebreakAnswerType tiebreakAnswerType;

	public TiebreakAnswerTypeAdapter(TiebreakAnswerType tiebreakAnswerType) {
		this.tiebreakAnswerType = tiebreakAnswerType;
	}

	@Override
	public boolean isBlankAnswer() {
		return Boolean.TRUE.equals(tiebreakAnswerType.isHiddenAnswer());
	}

	@Override
	public String getAnswerIdentification() {
		return tiebreakAnswerType.getAnswerIdentification();
	}

	@Override
	public List<AnswerInformationType> getAnswerInfo() {
		return tiebreakAnswerType.getAnswerInfo();
	}
}
