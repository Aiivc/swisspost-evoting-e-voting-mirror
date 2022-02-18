/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.attribute.service;

import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Interface AttributeService.
 */
public interface AttributeService {

	void deleteNotListedAttributes(Contest contest, Set<Attribute> newAttributes);

}
