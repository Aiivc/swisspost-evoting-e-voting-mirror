/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.model.repository.impl;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import org.springframework.stereotype.Repository;

import ch.post.it.evoting.configuration.model.entity.Role;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.configuration.model.repository.UserRepositoryCustom;

/**
 * The Class UserRepositoryImpl.
 */
@Repository
public class UserRepositoryImpl implements UserRepositoryCustom {

	/**
	 * The entity manager.
	 */
	@PersistenceContext
	private EntityManager entityManager;

	/**
	 * Find disabled users.
	 *
	 * @return the list of disabled users
	 */
	@Override
	public List<User> findDisabledUsers() {
		return entityManager.createQuery("from User where enabled = 0", User.class).getResultList();
	}

	@Override
	public List<User> findAll(final int offset, final int limit, final String orderFieldName, final String orderFieldDirection) {
		String queryString = "from User ";

		if (orderFieldName != null && orderFieldDirection != null) {
			queryString += "order by " + orderFieldName + " " + orderFieldDirection;
		}

		final TypedQuery<User> query = entityManager.createQuery(queryString, User.class);
		query.setFirstResult(offset * limit);
		query.setMaxResults(limit);

		return query.getResultList();
	}

	@Override
	public Role findRoleByName(final String roleName) {
		final TypedQuery<Role> query = entityManager.createQuery("from Role where name = :roleName ", Role.class);
		query.setParameter("roleName", roleName);

		final List<Role> roleList = query.getResultList();

		if (roleList.size() == 1) {
			return roleList.get(0);
		} else {
			return null;
		}
	}

	@Override
	public List<User> find(final String fieldName, final String fieldValue) {
		final TypedQuery<User> query = entityManager.createQuery("from User where " + fieldName + " = :fieldValue ", User.class);
		query.setParameter("fieldValue", fieldValue);

		final List<User> userList = query.getResultList();

		return userList;
	}

}
