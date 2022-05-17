/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.login;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.configuration.core.authorization.rest.bean.AuthorizationProfile;
import ch.post.it.evoting.configuration.core.commons.application.ApplicationVersion;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.account.ConfigurationUserDetails;
import ch.post.it.evoting.configuration.model.entity.Role;
import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class AuthSuccessTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AuthSuccessTest {

	/**
	 * The mock request.
	 */
	@Mock
	private HttpServletRequest mockRequest;

	/**
	 * The mock response.
	 */
	@Mock
	private HttpServletResponse mockResponse;

	/**
	 * The mock authentication.
	 */
	@Mock
	private Authentication mockAuthentication;

	/**
	 * The mock object.
	 */
	@Mock
	private Object mockObject;

	@Mock
	private HttpSession mockSession;

	@Mock
	private AuthorizationProfile mockAuthorizationProfile;

	/**
	 * The mock printout.
	 */
	@Mock
	private PrintWriter mockPrintout;

	@Mock
	private List<GrantedAuthority> mockGrantedAuthorities;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private AuthSuccess classUnderTest;

	/**
	 * Test on authentication success.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testOnAuthenticationSuccess() throws Exception {

		final ArrayList<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>();

		final Role role = new Role();
		role.setName("role1");

		LogUtil.info("User Role=" + role.getName());

		final GrantedAuthority authority = new GrantedAuthority() {
			private static final long serialVersionUID = 1111910744353756118L;

			@Override
			public String getAuthority() {
				return role.getName();
			}
		};

		authorities.add(authority);

		final User user = new User();
		final ConfigurationUserDetails configurationUserDetails = new ConfigurationUserDetails(user);
		user.setRole(role);

		// stubbing
		when(mockAuthentication.getPrincipal()).thenReturn(configurationUserDetails);

		when(mockRequest.getSession()).thenReturn(mockSession);

		when(mockResponse.getWriter()).thenReturn(mockPrintout);

		try (final MockedStatic<ApplicationVersion> ignored = Mockito.mockStatic(ApplicationVersion.class);
				final MockedConstruction<ObjectMapper> mapperMockedConstruction =
						Mockito.mockConstruction(ObjectMapper.class, prepareObjectMapper())) {
			Mockito.when(ApplicationVersion.getVersion()).thenReturn("version");

			// executing
			classUnderTest.onAuthenticationSuccess(mockRequest, mockResponse, mockAuthentication);

			// verifying
			verify(mockSession).setAttribute(eq("authorizationProfile"), any(AuthorizationProfile.class));

			assertEquals(mapperMockedConstruction.constructed().size(), 1);
			final ObjectMapper mockObjectMapper = mapperMockedConstruction.constructed().get(0);

			verify(mockObjectMapper).writeValueAsString(any(AuthorizationProfile.class));
			verify(mockResponse).setContentType("application/json; charset=UTF-8");
			verify(mockResponse).getWriter();
			verify(mockPrintout).print("mockedValueAsString");
			verify(mockPrintout).flush();
			verify(mockResponse).setStatus(HttpServletResponse.SC_OK);
		}
	}

	private MockedConstruction.MockInitializer<ObjectMapper> prepareObjectMapper() {
		return (mock, context) -> when(mock.writeValueAsString(any(AuthorizationProfile.class))).thenReturn("mockedValueAsString");
	}

	/**
	 * Test principal is not instance of ConfigurationUserDetails.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testPrincipalNOTinstanceofConfigurationUserDetails() throws Exception {

		when(mockAuthentication.getPrincipal()).thenReturn(mockObject);

		try {
			classUnderTest.onAuthenticationSuccess(mockRequest, mockResponse, mockAuthentication);
			fail("Expected a ServletException to be thrown");
		} catch (final ServletException e) {
			assertEquals("principal is NOT instanceof ConfigurationUserDetails", e.getMessage());
		}
	}

	/**
	 * Test build authorization profile.
	 *
	 * @throws JsonProcessingException the json processing exception
	 * @throws IOException             Signals that an I/O exception has occurred.
	 */
	@Test
	public void testBuildAuthorizationProfile() throws JsonProcessingException, IOException {

		final AuthorizationProfile authorizationProfile = classUnderTest.buildAuthorizationProfile(buildConfigurationUserDetails());

		final ObjectMapper objectMapper = new ObjectMapper();
		final String authorizationProfileString = objectMapper.writeValueAsString(authorizationProfile);

		assertNotNull(authorizationProfileString);
	}

	/**
	 * Builds the configuration user details.
	 *
	 * @return the configuration user details
	 */
	private ConfigurationUserDetails buildConfigurationUserDetails() {

		final User user = new User();
		user.setUsername("admin");
		user.setFirstName("Administrator");
		final Role role = new Role();
		role.setName("role1");
		user.setRole(role);

		final ConfigurationUserDetails details = new ConfigurationUserDetails(user);

		return details;
	}
}
