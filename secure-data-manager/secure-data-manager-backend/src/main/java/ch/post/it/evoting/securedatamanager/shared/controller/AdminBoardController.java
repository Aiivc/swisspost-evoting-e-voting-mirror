/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.service.AdminBoardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The admin board end-point.
 */
@RestController
@RequestMapping("/sdm-backend/adminboard-management")
@Tag(name = "Administration Board REST API")
public class AdminBoardController {

	private final AdminBoardService adminBoardService;

	public AdminBoardController(final AdminBoardService adminBoardService) {
		this.adminBoardService = adminBoardService;
	}

	/**
	 * Lists all admin boards.
	 *
	 * @return The list of admin boards as String.
	 */
	@GetMapping(value = "adminboards", produces = "application/json")
	@Operation(summary = "List administration boards", description = "Service to retrieve the list of administration boards.")
	public String getAdminBoards() {
		return adminBoardService.getAdminBoards();
	}

}
