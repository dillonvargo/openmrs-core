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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openmrs.util.OpenmrsClassLoader;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Tests {@link JspClassLoaderFilter}.
 */
class JspClassLoaderFilterTest {
	
	private JspClassLoaderFilter filter;
	
	private MockHttpServletRequest request;
	
	private MockHttpServletResponse response;
	
	private MockFilterChain chain;
	
	private ClassLoader originalClassLoader;
	
	@BeforeEach
	void setUp() {
		filter = new JspClassLoaderFilter();
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
		chain = new MockFilterChain();
		originalClassLoader = Thread.currentThread().getContextClassLoader();
	}
	
	@AfterEach
	void tearDown() {
		Thread.currentThread().setContextClassLoader(originalClassLoader);
	}
	
	@Test
	void init_shouldNotThrowException() {
		FilterConfig config = new MockFilterConfig();
		assertDoesNotThrow(() -> filter.init(config));
	}
	
	@Test
	void destroy_shouldNotThrowException() {
		assertDoesNotThrow(() -> filter.destroy());
	}
	
	@Test
	void doFilter_shouldSetOpenmrsClassLoaderAsContextClassLoader() throws IOException, ServletException {
		filter.doFilter(request, response, chain);
		
		ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
		assertSame(OpenmrsClassLoader.getInstance(), contextClassLoader,
			"Thread context classloader should be set to OpenmrsClassLoader");
	}
	
	@Test
	void doFilter_shouldContinueFilterChain() throws IOException, ServletException {
		filter.doFilter(request, response, chain);
		
		assertNotNull(chain.getRequest(), "Filter chain should have been invoked");
		assertNotNull(chain.getResponse(), "Filter chain should have been invoked");
	}
	
	@Test
	void doFilter_shouldSetClassLoaderEvenIfChainThrowsException() {
		MockFilterChain throwingChain = new MockFilterChain() {
			
			@Override
			public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res)
				throws IOException, ServletException {
				// verify classloader is set before chain execution
				assertSame(OpenmrsClassLoader.getInstance(), Thread.currentThread().getContextClassLoader());
				throw new ServletException("test exception");
			}
		};
		
		try {
			filter.doFilter(request, response, throwingChain);
		}
		catch (Exception e) {
			// expected
		}
		
		// The classloader should still be the OpenmrsClassLoader since JspClassLoaderFilter
		// does not restore it (unlike OpenmrsFilter which cleans up UserContext)
		assertSame(OpenmrsClassLoader.getInstance(), Thread.currentThread().getContextClassLoader());
	}
}
