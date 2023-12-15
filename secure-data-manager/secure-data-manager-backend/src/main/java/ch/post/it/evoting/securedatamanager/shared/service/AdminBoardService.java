/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.repository.AdministrationBoardRepository;

@Service
public class AdminBoardService {

	private final AdministrationBoardRepository administrationBoardRepository;

	public AdminBoardService(final AdministrationBoardRepository administrationBoardRepository) {
		this.administrationBoardRepository = administrationBoardRepository;
	}

	/**
	 * Gets the admin boards.
	 *
	 * @return the admin boards
	 */
	public String getAdminBoards() {
		return administrationBoardRepository.list();
	}
}
