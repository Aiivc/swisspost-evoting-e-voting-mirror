/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authorization.service;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.security.NoSuchAlgorithmException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import ch.post.it.evoting.configuration.core.account.service.UserService;
import ch.post.it.evoting.configuration.core.authorization.rest.bean.UpdateProfileRequest;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.PKBDFProxy;
import ch.post.it.evoting.configuration.model.entity.User;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;

/**
 * The Class ProfileValidatorTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ SecurityContextHolder.class })
public class ProfileValidatorTest {

	/**
	 * The class under.
	 */
	@InjectMocks
	private final ProfileValidator classUnder = new ProfileValidator();

	/**
	 * The mock security context.
	 */
	@Mock
	private SecurityContext mockSecurityContext;

	/**
	 * The mock authentication.
	 */
	@Mock
	private Authentication mockAuthentication;

	/**
	 * The mock user service.
	 */
	@Mock
	private UserService mockUserService;

	/**
	 * The mock pkbdf proxy.
	 */
	@Mock
	private PKBDFProxy mockPkbdfProxy;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		PowerMockito.mockStatic(SecurityContextHolder.class);
	}

	/**
	 * Test validate password happy path.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordHappyPath() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("new_Pasword0");
		updateProfileRequest.setConfirmNewPassword("new_Pasword0");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(0, errors.getAllErrors().size());
	}

	/**
	 * Test validate password wrong current.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordWrongCurrent() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("wrongPass");
		updateProfileRequest.setNewPassword("newPasword0$");
		updateProfileRequest.setConfirmNewPassword("newPasword0$");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("wrongPass");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.currentPassword.invalid", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password repeated dont match.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordRepeatedDontMatch() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("newPasword0$");
		updateProfileRequest.setConfirmNewPassword("dontmatch");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.confirm.new.password.not.match.repeated", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password empty current password.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordEmptyCurrentPassword() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("");
		updateProfileRequest.setNewPassword("newPasword0$");
		updateProfileRequest.setConfirmNewPassword("newPasword0$");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.current.password.null.or.empty", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password empty new password.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordEmptyNewPassword() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("");
		updateProfileRequest.setConfirmNewPassword("newPasword0$");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.new.password.null.or.empty", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password empty new confirm password.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordEmptyNewConfirmPassword() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("newPasword0$");
		updateProfileRequest.setConfirmNewPassword("");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.confirm.new.password.null.or.empty", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password new pass less than minimum.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordNewPassLessThanMinimum() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("aaaaa");
		updateProfileRequest.setConfirmNewPassword("aaaaa");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.new.password.requirements.not.satisfied", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password new pass not having required letters.
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordNewPassNotHavingRequiredLetters() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("012345678#");
		updateProfileRequest.setConfirmNewPassword("012345678#");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.new.password.requirements.not.satisfied", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password new pass not being equal to the current one
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordNewPassEqualToCurrent() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("admin");
		updateProfileRequest.setConfirmNewPassword("admin");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.new.password.equals.current", errors.getAllErrors().get(0).getCode());
	}

	/**
	 * Test validate password new pass having two consecutive equal letters which is invalid
	 *
	 * @throws NoSuchAlgorithmException  the no such algorithm exception
	 * @throws GeneralCryptoLibException the general crypto lib exception
	 */
	@Test
	public void testValidatePasswordNewPassHavingTwoConsecutiveEqualLetters() throws NoSuchAlgorithmException, GeneralCryptoLibException {

		/* Preparation */
		UpdateProfileRequest updateProfileRequest = new UpdateProfileRequest();
		updateProfileRequest.setCurrentPassword("admin");
		updateProfileRequest.setNewPassword("01234aa5678#");
		updateProfileRequest.setConfirmNewPassword("01234aa5678#");

		CustomAbstractBindingResult errors = new CustomAbstractBindingResult("CustomBinding");

		User user = new User();
		user.setPassword("currentDBPassword");
		user.setSalt("salt");

		/* Expectations */
		when(SecurityContextHolder.getContext()).thenReturn(mockSecurityContext);

		when(mockSecurityContext.getAuthentication()).thenReturn(mockAuthentication);

		when(mockAuthentication.isAuthenticated()).thenReturn(true);

		when(mockAuthentication.getName()).thenReturn("admin");

		when(mockUserService.findByUsername("admin")).thenReturn(user);

		when(mockPkbdfProxy.createPBKDF(Mockito.anyString(), Mockito.anyString())).thenReturn("currentDBPassword");

		/* Execution */
		classUnder.validate(updateProfileRequest, errors);

		/* Verification */
		assertEquals(1, errors.getAllErrors().size());
		assertEquals("user.new.password.requirements.not.satisfied", errors.getAllErrors().get(0).getCode());
	}
}
