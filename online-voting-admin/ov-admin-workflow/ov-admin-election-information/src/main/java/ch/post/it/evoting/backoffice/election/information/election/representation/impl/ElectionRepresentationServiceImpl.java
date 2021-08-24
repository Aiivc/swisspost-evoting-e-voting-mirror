/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.representation.impl;

import static java.util.Objects.isNull;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.backoffice.election.information.election.representation.ElectionRepresentationService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionRepresentation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;
import ch.post.it.evoting.backoffice.election.information.model.repository.RepresentationRepository;

/**
 * The Class ElectionRepresentationServiceImpl.
 */
@Service
public class ElectionRepresentationServiceImpl implements ElectionRepresentationService {

	@Autowired
	private RepresentationRepository representationRepository;

	@Override
	@Transactional
	public void assignElectionRepresentations(ElectionEvent electionEvent, Set<Option> options) {
		for (Option option : options) {
			if (isNull(option.getElectionRepresentation())) {
				ElectionRepresentation electionRepresentation = buildElectionRepresentation(electionEvent);
				option.setElectionRepresentation(electionRepresentation);
			}
		}
	}

	@Override
	public void storeElectionRepresentation(Stream<Representation> representations) {
		Iterable<Representation> representationsIterable = () -> representations.iterator();
		representationRepository.save(representationsIterable);
	}

	private ElectionRepresentation buildElectionRepresentation(ElectionEvent electionEvent) {
		Representation firstFreeRepresentation = findFirstAvailableGroupElementRepresentationByElectionEvent(electionEvent);

		ElectionRepresentation electionRepresentation = new ElectionRepresentation();
		electionRepresentation.getPrimaryKey().setElectionEvent(electionEvent);
		electionRepresentation.getPrimaryKey().setRepresentation(firstFreeRepresentation);
		return electionRepresentation;
	}

	private Representation findFirstAvailableGroupElementRepresentationByElectionEvent(final ElectionEvent electionEvent) {

		BigInteger g = new BigInteger(electionEvent.getEncryptionParameters().getEncryptionParameterG());

		// Request just one element, the lowest prime not used
		PageRequest pageRequest = new PageRequest(0, 1);

		List<Representation> firstRepresentationAvailable = representationRepository
				.findLowestAvailableRepresentationByElectionEvent(electionEvent, electionEvent.getEncryptionParameters().getId(), g, pageRequest);

		if (firstRepresentationAvailable != null && !firstRepresentationAvailable.isEmpty()) {
			return firstRepresentationAvailable.get(0);
		} else {
			throw new IllegalStateException("Failed to find a Representation for the Election Event, no more primes available to assign.");
		}
	}

}
