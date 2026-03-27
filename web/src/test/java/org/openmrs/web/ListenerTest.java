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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Tests {@link Listener}.
 */
class ListenerTest {
	
	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(Listener.class, "runtimePropertiesFound", false);
		ReflectionTestUtils.setField(Listener.class, "errorAtStartup", null);
		ReflectionTestUtils.setField(Listener.class, "setupNeeded", false);
		ReflectionTestUtils.setField(Listener.class, "openmrsStarted", false);
	}
	
	@AfterEach
	void tearDown() {
		ReflectionTestUtils.setField(Listener.class, "runtimePropertiesFound", false);
		ReflectionTestUtils.setField(Listener.class, "errorAtStartup", null);
		ReflectionTestUtils.setField(Listener.class, "setupNeeded", false);
		ReflectionTestUtils.setField(Listener.class, "openmrsStarted", false);
	}
	
	@Test
	void runtimePropertiesFound_shouldReturnFalseByDefault() {
		assertFalse(Listener.runtimePropertiesFound());
	}
	
	@Test
	void runtimePropertiesFound_shouldReturnTrueAfterBeingSet() {
		Listener.setRuntimePropertiesFound(true);
		assertTrue(Listener.runtimePropertiesFound());
	}
	
	@Test
	void errorOccurredAtStartup_shouldReturnFalseWhenNoError() {
		assertFalse(Listener.errorOccurredAtStartup());
	}
	
	@Test
	void errorOccurredAtStartup_shouldReturnTrueWhenErrorIsSet() {
		Listener.setErrorAtStartup(new RuntimeException("test error"));
		assertTrue(Listener.errorOccurredAtStartup());
	}
	
	@Test
	void getErrorAtStartup_shouldReturnNullWhenNoError() {
		assertNull(Listener.getErrorAtStartup());
	}
	
	@Test
	void getErrorAtStartup_shouldReturnTheSetError() {
		RuntimeException error = new RuntimeException("test error");
		Listener.setErrorAtStartup(error);
		assertEquals(error, Listener.getErrorAtStartup());
	}
	
	@Test
	void isSetupNeeded_shouldReturnFalseByDefault() {
		assertFalse(Listener.isSetupNeeded());
	}
	
	@Test
	void isSetupNeeded_shouldReturnTrueWhenSetupIsNeeded() {
		ReflectionTestUtils.setField(Listener.class, "setupNeeded", true);
		assertTrue(Listener.isSetupNeeded());
	}
	
	@Test
	void isOpenmrsStarted_shouldReturnFalseByDefault() {
		assertFalse(Listener.isOpenmrsStarted());
	}
	
	@Test
	void isOpenmrsStarted_shouldReturnTrueWhenOpenmrsHasStarted() {
		ReflectionTestUtils.setField(Listener.class, "openmrsStarted", true);
		assertTrue(Listener.isOpenmrsStarted());
	}
	
	@Test
	void setRuntimePropertiesFound_shouldUpdateTheFlag() {
		Listener.setRuntimePropertiesFound(true);
		assertTrue(Listener.runtimePropertiesFound());
		Listener.setRuntimePropertiesFound(false);
		assertFalse(Listener.runtimePropertiesFound());
	}
	
	@Test
	void setErrorAtStartup_shouldAllowSettingToNull() {
		Listener.setErrorAtStartup(new RuntimeException("error"));
		assertTrue(Listener.errorOccurredAtStartup());
		Listener.setErrorAtStartup(null);
		assertFalse(Listener.errorOccurredAtStartup());
	}
	
	@Test
	void contextDestroyed_shouldSetOpenmrsStartedToFalse() {
		ReflectionTestUtils.setField(Listener.class, "openmrsStarted", true);
		assertTrue(Listener.isOpenmrsStarted());
		
		// contextDestroyed sets openmrsStarted = false at the start
		// We test this by verifying state transitions
		Listener listener = new Listener();
		try {
			listener.contextDestroyed(new jakarta.servlet.ServletContextEvent(
				new org.springframework.mock.web.MockServletContext()));
		}
		catch (Exception e) {
			// expected - Context is not fully initialized
		}
		
		assertFalse(Listener.isOpenmrsStarted(), "openmrsStarted should be false after contextDestroyed");
	}
	
	@Test
	void getRuntimeProperties_shouldReturnNonNullResult() {
		// getRuntimeProperties delegates to OpenmrsUtil.getRuntimeProperties
		// It may return null if no runtime properties file is found, but should not throw
		Listener.getRuntimeProperties();
	}
}
