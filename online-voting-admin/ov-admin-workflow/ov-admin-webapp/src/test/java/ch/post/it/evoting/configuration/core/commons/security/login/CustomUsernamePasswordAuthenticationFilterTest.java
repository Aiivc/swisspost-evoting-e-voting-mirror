/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.security.login;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletResponse;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.Whitebox;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;

/**
 * The Class CustomUsernamePasswordAuthenticationFilterTest.
 */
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
		MockitoAnnotations.initMocks(this);
		request = new MockHttpServletRequest();
		classUnderTest = new CustomUsernamePasswordAuthenticationFilter();

		Whitebox.setInternalState(classUnderTest, "jsonUsername", jsonUsername);
		Whitebox.setInternalState(classUnderTest, "jsonPw", jsonPw);
	}

	/**
	 * Test obtain username.
	 */
	@Test
	public void testObtainUsername() {
		final String str = classUnderTest.obtainUsername(request);
		assertEquals(jsonUsername, str);
	}

	/**
	 * Test obtain password.
	 */
	@Test
	public void testObtainPassword() {
		final String str = classUnderTest.obtainPassword(request);
		assertEquals(jsonPw, str);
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
