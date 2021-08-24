/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;

/**
 * The Interface OptionRepository.
 */
public interface OptionRepository extends JpaRepository<Option, String> {

	List<Option> findByAttribute(Attribute attribute);

	List<Option> findByAttributeId(String attributeId);

}
