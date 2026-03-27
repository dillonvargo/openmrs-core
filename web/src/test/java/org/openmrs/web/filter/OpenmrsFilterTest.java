/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.web.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openmrs.api.APIException;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.UserContext;
import org.openmrs.web.WebConstants;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Tests {@link OpenmrsFilter}.
 */
class OpenmrsFilterTest {
	
	private OpenmrsFilter filter;
	
	private MockHttpServletRequest request;
	
	private MockHttpServletResponse response;
	
	private MockFilterChain chain;
	
	@BeforeEach
	void setUp() {
		filter = new OpenmrsFilter();
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
		chain = new MockFilterChain();
	}
	
	@AfterEach
	void tearDown() {
		Context.clearUserContext();
	}
	
	@Test
	void doFilterInternal_shouldCreateUserContextAndSetOnSessionIfNoneExists() throws ServletException, IOException {
		filter.doFilterInternal(request, response, chain);
		
		Object userContext = request.getSession().getAttribute(WebConstants.OPENMRS_USER_CONTEXT_HTTPSESSION_ATTR);
		assertNotNull(userContext, "UserContext should be set on session");
	}
	
	@Test
	void doFilterInternal_shouldSetInitReqUniqueIdAttribute() throws ServletException, IOException {
		filter.doFilterInternal(request, response, chain);
		
		Object uniqueId = request.getAttribute(WebConstants.INIT_REQ_UNIQUE_ID);
		assertNotNull(uniqueId, "INIT_REQ_UNIQUE_ID should be set as request attribute");
	}
	
	@Test
	void doFilterInternal_shouldSetDefaultUsernameToAnonymous() throws ServletException, IOException {
		filter.doFilterInternal(request, response, chain);
		
		assertEquals("-anonymous user-", request.getSession().getAttribute("username"));
	}
	
	@Test
	void doFilterInternal_shouldSetLocaleOnSession() throws ServletException, IOException {
		filter.doFilterInternal(request, response, chain);
		
		assertNotNull(request.getSession().getAttribute("locale"), "Locale should be set on session");
	}
	
	@Test
	void doFilterInternal_shouldReuseExistingUserContextFromSession() throws ServletException, IOException {
		UserContext existingContext = new UserContext(Context.getAuthenticationScheme());
		request.getSession().setAttribute(WebConstants.OPENMRS_USER_CONTEXT_HTTPSESSION_ATTR, existingContext);
		
		filter.doFilterInternal(request, response, chain);
		
		Object userContext = request.getSession().getAttribute(WebConstants.OPENMRS_USER_CONTEXT_HTTPSESSION_ATTR);
		assertEquals(existingContext, userContext, "Should reuse existing UserContext");
	}
	
	@Test
	void doFilterInternal_shouldSetNoCacheHeadersForCsrfguardRequests() throws ServletException, IOException {
		request.setRequestURI("/openmrs/csrfguard");
		
		filter.doFilterInternal(request, response, chain);
		
		assertEquals("no-cache, no-store, must-revalidate", response.getHeader("Cache-Control"));
		assertEquals("no-cache", response.getHeader("Pragma"));
		assertEquals("0", response.getHeader("Expires"));
	}
	
	@Test
	void doFilterInternal_shouldNotSetNoCacheHeadersForNonCsrfguardRequests() throws ServletException, IOException {
		request.setRequestURI("/openmrs/some-page");
		
		filter.doFilterInternal(request, response, chain);
		
		assertNull(response.getHeader("Cache-Control"));
		assertNull(response.getHeader("Pragma"));
		assertNull(response.getHeader("Expires"));
	}
	
	@Test
	void doFilterInternal_shouldClearUserContextAfterFilterChain() throws ServletException, IOException {
		filter.doFilterInternal(request, response, chain);
		
		// After the filter completes, Context.clearUserContext() is called, so
		// calling getUserContext() should throw an APIException
		assertThrows(APIException.class, Context::getUserContext,
			"UserContext should be cleared from thread after filter chain");
	}
	
	@Test
	void doFilterInternal_shouldClearUserContextEvenWhenChainThrowsException() {
		FilterChain throwingChain = (req, res) -> {
			throw new ServletException("test exception");
		};
		
		try {
			filter.doFilterInternal(request, response, throwingChain);
		}
		catch (Exception e) {
			// expected
		}
		
		// After the filter completes (even with exception), Context.clearUserContext() is called,
		// so calling getUserContext() should throw an APIException
		assertThrows(APIException.class, Context::getUserContext,
			"UserContext should be cleared even when exception is thrown");
	}
	
	@Test
	void doFilterInternal_shouldContinueFilterChain() throws ServletException, IOException {
		filter.doFilterInternal(request, response, chain);
		
		assertNotNull(chain.getRequest(), "Filter chain should have been invoked");
		assertNotNull(chain.getResponse(), "Filter chain should have been invoked");
	}
	
	@Test
	void destroy_shouldNotThrowException() {
		filter.destroy();
	}
}
