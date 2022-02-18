/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;

/**
 * The Interface ElectoralBoardMemberRepository.
 */
public interface ElectoralBoardMemberRepository extends JpaRepository<ElectoralBoardMember, String> {

}
