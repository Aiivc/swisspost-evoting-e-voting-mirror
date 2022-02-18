/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.account.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.configuration.model.repository.UserRepository;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * The Class UserServiceImpl.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

	/**
	 * The _user repository.
	 */
	@Autowired
	private UserRepository _userRepository;

	/**
	 * The pkbdf proxy.
	 */
	@Autowired
	private PKBDFProxy pkbdfProxy;

	/**
	 * Uses the repository to get the user from the model.
	 *
	 * @param username the username
	 * @return the user
	 */
	@Override
	public User findByUsername(final String username) {

		LogUtil.info("Searching user with username=" + username);

		return _userRepository.findByUsernameIgnoreCase(username);
	}

	/**
	 * Update user.
	 *
	 * @param updateProfileRequest the update profile request
	 * @param userName             the user name
	 * @return the user
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 * @see UserService#updateUser(UpdateProfileRequest, String)
	 */
	@Override
	public User updateUser(final UpdateProfileRequest updateProfileRequest, final String userName)
			throws NoSuchAlgorithmException, GeneralCryptoLibException {

		LogUtil.info("Updating user profile ");

		final User user = _userRepository.findByUsernameIgnoreCase(userName);

		final byte[] passInMd5 = MessageDigest.getInstance("MD5").digest(updateProfileRequest.getNewPassword().getBytes(StandardCharsets.UTF_8));
		final String passInHex = Hex.encodeHexString(passInMd5);
		final String derivedPassword = pkbdfProxy.createPBKDF(passInHex, user.getSalt());
		user.setPassword(derivedPassword);
		user.setPasswordActivated(true);
		_userRepository.save(user);

		return user;
	}

}
