/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class JavaVersionTest {
	
	@Test
	public void validateJavaVersion_shouldPassIfTheCurrentJVMVersionIsJava17OrLater() {
		OpenmrsUtil.validateJavaVersion();
	}
	
	@Test
	public void getMajorJavaVersion_shouldParseModernJavaVersions() {
		assertEquals(17, OpenmrsUtil.getMajorJavaVersion("17.0.1"));
		assertEquals(21, OpenmrsUtil.getMajorJavaVersion("21.0.2"));
		assertEquals(17, OpenmrsUtil.getMajorJavaVersion("17"));
		assertEquals(22, OpenmrsUtil.getMajorJavaVersion("22.0.0"));
	}
	
	@Test
	public void getMajorJavaVersion_shouldParseLegacyJavaVersions() {
		assertEquals(8, OpenmrsUtil.getMajorJavaVersion("1.8.0_292"));
		assertEquals(7, OpenmrsUtil.getMajorJavaVersion("1.7.0_80"));
		assertEquals(6, OpenmrsUtil.getMajorJavaVersion("1.6.0_45"));
	}
	
	@Test
	public void getMajorJavaVersion_shouldHandleEarlyAccessVersions() {
		assertEquals(22, OpenmrsUtil.getMajorJavaVersion("22-ea"));
		assertEquals(23, OpenmrsUtil.getMajorJavaVersion("23+36"));
		assertEquals(24, OpenmrsUtil.getMajorJavaVersion("24-ea+19"));
	}
	
	@Test
	public void getMajorJavaVersion_shouldThrowExceptionForInvalidVersionString() {
		assertThrows(IllegalArgumentException.class, () -> {
			OpenmrsUtil.getMajorJavaVersion("");
		});
		
		assertThrows(NumberFormatException.class, () -> {
			OpenmrsUtil.getMajorJavaVersion("invalid");
		});
	}
}
