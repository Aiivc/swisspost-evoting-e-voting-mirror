/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionRepresentation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;

/**
 * The Interface ContestRepository.
 */
public interface ElectionRepresentationRepository extends JpaRepository<ElectionRepresentation, String> {

	List<ElectionRepresentation> findByOptionIn(Set<Option> options);
}
