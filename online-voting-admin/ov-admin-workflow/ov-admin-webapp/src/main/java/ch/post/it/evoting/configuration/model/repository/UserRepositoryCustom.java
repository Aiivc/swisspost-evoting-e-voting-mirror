/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.model.repository;

import java.util.List;

import ch.post.it.evoting.configuration.model.entity.Role;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Interface UserRepositoryCustom.
 */
public interface UserRepositoryCustom {

	/**
	 * Find disabled users.
	 *
	 * @return the list of disabled users
	 */
	List<User> findDisabledUsers();

	/**
	 * Find users with sorting and pagination
	 *
	 * @param offset
	 * @param limit
	 * @param orderFieldName
	 * @param orderFieldDirection
	 * @return the list of users
	 */
	List<User> findAll(int offset, int limit, String orderFieldName, String orderFieldDirection);

	/**
	 * Find user role by name
	 *
	 * @param role name
	 * @return the role
	 */
	Role findRoleByName(String role);

	/**
	 * Find users by key value
	 *
	 * @param fieldName
	 * @param fieldValue
	 * @return user list
	 */
	List<User> find(String fieldName, String fieldValue);
}
