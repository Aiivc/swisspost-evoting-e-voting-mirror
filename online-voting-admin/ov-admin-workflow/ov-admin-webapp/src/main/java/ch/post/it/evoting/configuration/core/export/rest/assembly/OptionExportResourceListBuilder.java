/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionRepresentation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionRepresentationRepository;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.exception.SDMExportException;
import ch.post.it.evoting.configuration.core.export.rest.resource.OptionExportResource;

/**
 * The Class ContestExportResourceListBuilder.
 */
@Component
class OptionExportResourceListBuilder {

	private static final int MAXIMUM_OPTION_NUMBER_IN_A_CONTAINS_QUERY = 500;

	@Autowired
	private ElectionRepresentationRepository electionRepresentationRepository;

	static List<Set<Option>> splitSetIntoBatches(final Set<Option> options, final int maxOptionsPerBatch) {
		// partitionsCount = (division without remainder) + (if there is remainder then add 1, else add
		// 0)
		final int partitionsCount = (options.size() + maxOptionsPerBatch - 1) / maxOptionsPerBatch;
		final List<Set<Option>> splitSets = new ArrayList<Set<Option>>(partitionsCount);
		for (int i = 0; i < partitionsCount; i++) {
			splitSets.add(new HashSet<Option>());
		}

		int index = 0;
		for (final Option object : options) {
			splitSets.get(index++ % partitionsCount).add(object);
		}
		return splitSets;
	}

	public List<OptionExportResource> build(final Set<Question> questions) {

		LogUtil.info("Building list of OptionExportResource...");

		final List<OptionExportResource> optionExportResources = new ArrayList<>();

		for (final Question question : questions) {
			final Set<Option> options = question.getOptions();
			final List<ElectionRepresentation> retrieveOptionRepresentation = retrieveOptionRepresentation(options);
			for (final Option option : options) {
				final OptionExportResource resource = new OptionExportResource();
				resource.setId(option.getId());
				resource.setAttribute(option.getAttribute().getId());
				resource.setRepresentation(retrieveOptionRepresentation(retrieveOptionRepresentation, option).toString());
				optionExportResources.add(resource);
			}
		}

		return optionExportResources;
	}

	private BigInteger retrieveOptionRepresentation(final List<ElectionRepresentation> electionRepresentations, final Option option) {
		ElectionRepresentation foundElectionRepresentation = null;
		for (final ElectionRepresentation electionRepresentation : electionRepresentations) {
			if (electionRepresentation.getOption().equals(option)) {
				if (foundElectionRepresentation != null) {
					throwInvalidRepresentationAssignationError(option);
				}
				foundElectionRepresentation = electionRepresentation;
			}
		}
		if (foundElectionRepresentation == null) {
			throwInvalidRepresentationAssignationError(option);
		}

		return foundElectionRepresentation.getPrimaryKey().getRepresentation().getPrimaryKey().getId();
	}

	private void throwInvalidRepresentationAssignationError(final Option option) {
		final SDMExportException sDMExportException = new SDMExportException("Invalid election representation assignation for option: " + option.getId());
		sDMExportException.setCode("not.unique.option.representation");
		throw sDMExportException;
	}

	private List<ElectionRepresentation> retrieveOptionRepresentation(final Set<Option> options) {
		if (options.size() <= MAXIMUM_OPTION_NUMBER_IN_A_CONTAINS_QUERY) {
			return electionRepresentationRepository.findByOptionIn(options);
		} else {
			final List<ElectionRepresentation> toBeReturned = new ArrayList<>();
			final List<Set<Option>> splitSetIntoBatches = splitSetIntoBatches(options, MAXIMUM_OPTION_NUMBER_IN_A_CONTAINS_QUERY);
			for (final Set<Option> set : splitSetIntoBatches) {
				toBeReturned.addAll(electionRepresentationRepository.findByOptionIn(set));
			}
			return toBeReturned;
		}
	}
}
