/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.representation;

import java.util.Set;
import java.util.stream.Stream;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;

/**
 * The Interface ElectionRepresentationService.
 */
public interface ElectionRepresentationService {

	/**
	 * Assign election representations to the given option set
	 *
	 * @param electionEvent the election event.
	 * @param options       the options.
	 */
	void assignElectionRepresentations(ElectionEvent electionEvent, Set<Option> options);

	void storeElectionRepresentation(Stream<Representation> representations);
}
