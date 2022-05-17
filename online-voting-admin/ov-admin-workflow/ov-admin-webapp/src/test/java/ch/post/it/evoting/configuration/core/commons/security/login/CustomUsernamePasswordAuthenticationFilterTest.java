/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.login;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletResponse;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;

/**
 * The Class CustomUsernamePasswordAuthenticationFilterTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomUsernamePasswordAuthenticationFilterTest {

	/**
	 * The json username.
	 */
	private final String jsonUsername = "admin";
	/**
	 * The json password.
	 */
	private final String jsonPw = "password";
	/**
	 * The mock response.
	 */
	@Mock
	private HttpServletResponse mockResponse;
	/**
	 * The request.
	 */
	private MockHttpServletRequest request;
	/**
	 * The class under test.
	 */
	@InjectMocks
	private CustomUsernamePasswordAuthenticationFilter classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		request = new MockHttpServletRequest();
	}

	/**
	 * Test wrong header.
	 */
	@Test
	public void testWrongHeader() {
		request.setContentType("text/plain");

		final Authentication authentication = classUnderTest.attemptAuthentication(request, mockResponse);

		assertNull(authentication);
	}

	/**
	 * Test buildLoginRequest().
	 */
	@Test
	public void testBuildLoginRequest() {

		final String str = "{\"username\":\"panos\",\"password\":\"abc@4\"}";
		final byte[] bytes = str.getBytes(StandardCharsets.UTF_8);

		request.setContent(bytes);

		final LoginRequest loginRequest = classUnderTest.buildLoginRequest(request);

		assertEquals("panos", loginRequest.getUsername());
		assertEquals("abc@4", loginRequest.getPassword());
	}

	/**
	 * Assert that buildLoginRequest() throws JsonParseException.
	 */
	@Test
	public void testBuildLoginRequestJsonParseException() {

		final String str = "{\"username\":\"panos\"12314523,\"password\":\"abc@4\"}";
		final byte[] bytes = str.getBytes(StandardCharsets.UTF_8);

		request.setContent(bytes);

		try {
			classUnderTest.buildLoginRequest(request);
			fail("Expected an AuthenticationServiceException to be thrown");
		} catch (final AuthenticationServiceException e) {
			assertThat(e.getMessage(), containsString("JsonParseException"));
		}
	}

	/**
	 * Assert that buildLoginRequest() throws JsonMappingException.
	 */
	@Test
	public void testBuildLoginRequestJsonMappingException() {

		final String str = "\"username\":\"panos\",\"password\":\"abc@4\"}";
		final byte[] bytes = str.getBytes(StandardCharsets.UTF_8);

		request.setContent(bytes);

		try {
			classUnderTest.buildLoginRequest(request);
			fail("Expected an AuthenticationServiceException to be thrown");
		} catch (final AuthenticationServiceException e) {
			assertThat(e.getMessage(), containsString("JsonMappingException"));
		}
	}
}
