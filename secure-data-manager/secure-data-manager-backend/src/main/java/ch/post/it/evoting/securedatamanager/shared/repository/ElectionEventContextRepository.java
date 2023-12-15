/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.repository;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.securedatamanager.shared.domain.ElectionEventContextEntity;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseManager;

@Repository
public class ElectionEventContextRepository extends AbstractEntityRepository {

	@Autowired
	public ElectionEventContextRepository(final DatabaseManager databaseManager) {
		super(databaseManager);
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	@Override
	protected String entityName() {
		return ElectionEventContextEntity.class.getSimpleName();
	}

}
