/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.Comparator;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;

/**
 * Adapter for {@link StandardAnswerType}.
 */
public final class StandardAnswerTypeAdapter implements AnswerType {

	final StandardAnswerType standardAnswerType;

	public StandardAnswerTypeAdapter(final StandardAnswerType standardAnswerType) {
		this.standardAnswerType = standardAnswerType;
	}

	@Override
	public boolean isBlankAnswer() {
		return ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AnswerType.EMPTY.name().equals(standardAnswerType.getStandardAnswerType());
	}

	@Override
	public String getAnswerIdentification() {
		return standardAnswerType.getAnswerIdentification();
	}

	@Override
	public ImmutableList<AnswerInformationType> getAnswerInfo() {
		return standardAnswerType.getAnswerInfo().stream()
				.sorted(Comparator.comparing(AnswerInformationType::getLanguage))
				.collect(toImmutableList());
	}
}
