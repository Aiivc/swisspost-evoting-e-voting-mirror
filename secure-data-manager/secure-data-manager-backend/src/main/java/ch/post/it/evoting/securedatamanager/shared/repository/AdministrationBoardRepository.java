/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.repository;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.evotinglibraries.domain.election.AdministrationBoard;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseManager;

/**
 * Implementation of operations with administration board.
 */
@Repository
@Transactional(propagation = Propagation.MANDATORY)
public class AdministrationBoardRepository extends AbstractEntityRepository {

	/**
	 * Constructor.
	 *
	 * @param databaseManager
	 */
	@Autowired
	public AdministrationBoardRepository(final DatabaseManager databaseManager) {
		super(databaseManager);
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	@Override
	protected String entityName() {
		return AdministrationBoard.class.getSimpleName();
	}
}
