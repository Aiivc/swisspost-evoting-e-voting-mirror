/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import org.springframework.stereotype.Service;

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
