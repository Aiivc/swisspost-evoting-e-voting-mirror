/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.util.StringMatrixTransformUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.QuestionExportResource;

/**
 * The Class ContestExportResourceListBuilder.
 */
@Component
class QuestionExportResourceListBuilder {

	public List<QuestionExportResource> build(final Set<Question> questions) {

		LogUtil.info("Building list of QuestionExportResource...");

		List<QuestionExportResource> questionExportResources = new ArrayList<>();

		for (Question question : questions) {
			QuestionExportResource resource = new QuestionExportResource();
			resource.setId(question.getId());
			resource.setMin(String.valueOf(question.getMin()));
			resource.setMax(String.valueOf(question.getMax()));
			resource.setAccumulation(String.valueOf(question.getAccumulation()));
			resource.setFusions(StringMatrixTransformUtil.fromStringToMatrix(question.getFusions()));
			resource.setWriteIn(Boolean.toString(question.getWriteIn().intValue() == 1));
			resource.setAttribute(question.getAttribute().getId());
			resource.setBlankAttribute(question.getBlankAttribute().getId());
			resource.setWriteInAttribute(question.getWriteInAttribute().getId());
			questionExportResources.add(resource);
		}

		return questionExportResources;
	}
}
