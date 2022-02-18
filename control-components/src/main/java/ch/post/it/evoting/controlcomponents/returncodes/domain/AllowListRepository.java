/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.domain;

import org.springframework.data.repository.CrudRepository;

public interface AllowListRepository extends CrudRepository<AllowListEntity, AllowListEntityPrimaryKey> {
}
