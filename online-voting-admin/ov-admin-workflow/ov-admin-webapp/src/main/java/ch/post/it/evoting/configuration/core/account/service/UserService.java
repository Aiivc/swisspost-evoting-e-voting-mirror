/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.account.service;

import java.security.NoSuchAlgorithmException;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * The Interface UserService.
 */
public interface UserService {

	/**
	 * Find by username.
	 *
	 * @param username the username
	 * @return the user
	 */
	User findByUsername(String username);

	/**
	 * Updates an user profile.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param userName             the user name
	 * @return the user
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	User updateUser(UpdateProfileRequest updateProfileRequest, String userName) throws NoSuchAlgorithmException, GeneralCryptoLibException;

}
