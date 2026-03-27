/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.web;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Tests {@link StaticDispatcherServlet}.
 */
class StaticDispatcherServletTest {
	
	@Test
	void constructor_shouldCreateNewInstance() {
		StaticDispatcherServlet servlet = new StaticDispatcherServlet();
		assertNotNull(servlet);
	}
	
	@Test
	void stopAndCloseApplicationContext_shouldNotThrowWhenContextIsNull() {
		StaticDispatcherServlet servlet = new StaticDispatcherServlet();
		// When no web application context is set, getWebApplicationContext returns null
		// and stopAndCloseApplicationContext catches the resulting NullPointerException
		assertDoesNotThrow(servlet::stopAndCloseApplicationContext);
	}
}
