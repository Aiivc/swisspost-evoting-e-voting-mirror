/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.usermanagement.service.impl;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.List;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResource;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserListResourceWithPagination;
import ch.post.it.evoting.configuration.core.usermanagement.rest.resource.UserResource;
import ch.post.it.evoting.configuration.core.usermanagement.service.UserManagementService;
import ch.post.it.evoting.configuration.core.usermanagement.service.beans.UserResourceResponse;
import ch.post.it.evoting.configuration.model.entity.Role;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.configuration.model.repository.UserRepository;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * Service for accessing the users
 */
@Service
public class UserManagementServiceImpl implements UserManagementService {

	private static final String DEFAULT_USER_SALT = "5h7WODAL7rjRvlKcWWbijiXqnmT7oO6WVIf1BDjLncU=";

	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PKBDFProxy pkbdfProxy;

	@Override
	public UserListResourceWithPagination listUsers(final PaginationInfo paginationInfo) {

		paginationInfoValidator.validateOffsetAndLimit(paginationInfo, ErrorResults.createAbstractBindingResult());

		LogUtil.info(ActionOnResource.READ,
				"Listing users pagination offset " + paginationInfo.getFinalOffset() + " and size " + paginationInfo.getFinalLimit());

		UserListResourceWithPagination userListResource = new UserListResourceWithPagination();

		performSearchOfUsersAndHandleResults(paginationInfo, userListResource);

		return userListResource;
	}

	private void performSearchOfUsersAndHandleResults(final PaginationInfo paginationInfo, final UserListResourceWithPagination userListResource) {

		buildPagination(paginationInfo, userListResource);

		String orderFieldName = paginationInfo.getOrderFieldNames();
		if ("modificationDate".equals(orderFieldName)) {
			orderFieldName = "modified";
		}

		Iterable<User> userList = userRepository
				.findAll(paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit(), orderFieldName, paginationInfo.getOrderDirections());

		handleUserListResult(userListResource, userList);
	}

	private void handleUserListResult(final UserListResource userListResource, Iterable<User> userList) {
		for (User user : userList) {
			UserResource userResource = new UserResource();
			userResource.setId(user.getId());
			userResource.setUsername(user.getUsername());
			userResource.setCreated(DateTimeHelper.getDateFormattedToUTCWithISO(user.getCreated()));
			userResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(user.getModified()));
			userResource.setFirstName(user.getFirstName());
			userResource.setLastName(user.getLastName());
			userResource.setEnabled(user.isEnabled());
			userResource.setPhoneNumber(user.getPhoneNumber());
			userResource.setEmail(user.getEmail());
			userResource.setAdditionalInformation(user.getAdditionalInformation());

			if (user.getRole() != null) {
				userResource.setRole(user.getRole().getName());
			}

			userListResource.getEntities().add(userResource);
		}
	}

	private void buildPagination(final PaginationInfo paginationInfo, final UserListResourceWithPagination userListResource) {
		userListResource.getPagination().setCount(userRepository.count());
		userListResource.getPagination().setLimit(paginationInfo.getFinalLimit());
		userListResource.getPagination().setOffset(paginationInfo.getFinalOffset());
	}

	@Override
	public UserResourceResponse createUser(UserResource userResource) {
		UserResourceResponse response = new UserResourceResponse();

		try {
			if (checkUserIfExists(userResource)) {
				ResponseError error = new ResponseError();
				error.setMessage("Username already exists");
				error.setCode("username.exists");
				response.getErrors().add(error);
				return response;
			}

			User user = new User();
			user.setId(PrimaryKeyGenerator.generate());
			user.setCreated(new Date());
			user.setSalt(DEFAULT_USER_SALT);
			assignUserFields(userResource, user, response);
			assignRole(userResource, user, response);

			if (response.getErrors().isEmpty()) {
				userRepository.save(user);
				response.setId(user.getId());
				response.setCreated(DateTimeHelper.getDateFormattedToUTCWithISO(user.getCreated()));
			}
		} catch (JpaSystemException e) {
			ResponseError error = new ResponseError();
			error.setMessage(e.getMessage());
			response.getErrors().add(error);

			LogUtil.error(e, "Exception accessing the database to create user");
		}

		return response;
	}

	private void assignUserFields(UserResource userResource, User user, UserResourceResponse response) {
		user.setModified(new Date());
		user.setUsername(userResource.getUsername());
		user.setEmail(userResource.getEmail());
		user.setFirstName(userResource.getFirstName());
		user.setLastName(userResource.getLastName());
		user.setPhoneNumber(userResource.getPhoneNumber());
		user.setAdditionalInformation(userResource.getAdditionalInformation());
		user.setEnabled(userResource.isEnabled());

		if (!StringUtils.isEmpty(userResource.getPassword())) {
			try {
				String encryptedPassword = getDerivedPassword(userResource.getPassword(), user.getSalt());
				user.setPassword(encryptedPassword);
				user.setPasswordActivated(false);
			} catch (GeneralCryptoLibException | NoSuchAlgorithmException ex) {
				LogUtil.warn(ex, "Error trying to assign user fields.");
				ResponseError error = new ResponseError();
				error.setMessage("Error saving user");
				error.setCode("user.save.error");
				response.getErrors().add(error);
			}
		}
	}

	private String getDerivedPassword(final String password, final String salt) throws NoSuchAlgorithmException, GeneralCryptoLibException {
		byte[] passInMd5 = MessageDigest.getInstance("MD5").digest(password.getBytes(StandardCharsets.UTF_8));
		String passInHex = Hex.encodeHexString(passInMd5);
		final String derivedPassword = pkbdfProxy.createPBKDF(passInHex, salt);
		return derivedPassword;
	}

	private boolean checkUserIfExists(UserResource userResource) {
		return checkUserIfExists(userResource, null, null);
	}

	private boolean checkUserIfExists(UserResource userResource, String ignoreUserWithFieldName, String ignoreUserWithFieldValue) {
		User user = userRepository.findByUsernameIgnoreCase(userResource.getUsername());
		if (user != null) {
			if (ignoreUserWithFieldName == null) {
				return true;
			} else {
				try {
					Field field = User.class.getDeclaredField(ignoreUserWithFieldName);
					field.setAccessible(true);
					Object value = field.get(user);
					return value == null || !value.equals(ignoreUserWithFieldValue);
				} catch (IllegalAccessException | NoSuchFieldException ex) {
					LogUtil.warn(ex, "Error trying to check user if exists.");
					return false;
				}
			}
		}

		return false;
	}

	private void assignRole(UserResource userResource, User user, UserResourceResponse response) {
		if (userResource.getRole() != null) {
			Role role = userRepository.findRoleByName(userResource.getRole());
			if (role != null) {
				user.setRole(role);
			} else {
				ResponseError error = new ResponseError();
				error.setCode("role.notfound");
				error.setMessage("Role does not exist");
				response.getErrors().add(error);
			}
		}
	}

	@Override
	public UserListResource getUsers(String fieldName, String fieldValue) {

		LogUtil.info(ActionOnResource.READ, "Searching users with " + fieldName + " = " + fieldValue);

		UserListResource userListResource = new UserListResource();

		performSearchOfUsersAndHandleResults(fieldName, fieldValue, userListResource);

		return userListResource;
	}

	private void performSearchOfUsersAndHandleResults(String fieldName, String fieldValue, UserListResource userListResource) {

		Iterable<User> userList = userRepository.find(fieldName, fieldValue);

		handleUserListResult(userListResource, userList);
	}

	@Override
	public UserResourceResponse updateUser(UserResource userResource, String fieldName, String fieldValue) {

		LogUtil.info(ActionOnResource.UPDATE, "Updating user with " + fieldName + " = " + fieldValue);

		UserResourceResponse response = new UserResourceResponse();

		List<User> userList = userRepository.find(fieldName, fieldValue);

		if (checkUserIfExists(userResource, fieldName, fieldValue)) {
			ResponseError error = new ResponseError();
			error.setMessage("Username already exists");
			error.setCode("username.exists");
			response.getErrors().add(error);
			return response;
		}

		if (userList.size() != 1) {
			ResponseError error = new ResponseError();
			error.setCode("user.unexpectedfound");
			error.setMessage("Unexpected number of users to update found, expected: 1, found " + userList.size());
			response.getErrors().add(error);
			return response;
		}

		User user = userList.get(0);
		assignUserFields(userResource, user, response);
		assignRole(userResource, user, response);

		if (response.getErrors().isEmpty()) {
			userRepository.save(user);
		}

		return response;
	}

	@Override
	public RemoveEntitiesResponse removeUsers(EntitiesToRemove entitiesToRemove) {
		LogUtil.info(ActionOnResource.UPDATE, "Remove user(s)");

		RemoveEntitiesResponse response = new RemoveEntitiesResponse();

		for (String removeEntityId : entitiesToRemove.getIdsToRemove()) {
			userRepository.delete(removeEntityId);
		}

		response.setTotalEntities(entitiesToRemove.getIdsToRemove().size());
		return response;
	}
}
