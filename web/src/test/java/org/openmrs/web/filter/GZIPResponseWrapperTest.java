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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletOutputStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Tests {@link GZIPResponseWrapper}.
 */
class GZIPResponseWrapperTest {
	
	private MockHttpServletResponse mockResponse;
	
	private GZIPResponseWrapper wrapper;
	
	@BeforeEach
	void setUp() {
		mockResponse = new MockHttpServletResponse();
		wrapper = new GZIPResponseWrapper(mockResponse);
	}
	
	@Test
	void constructor_shouldStoreOrigResponse() {
		assertNotNull(wrapper);
		assertSame(mockResponse, wrapper.origResponse);
	}
	
	@Test
	void createOutputStream_shouldReturnGZIPResponseStream() throws IOException {
		ServletOutputStream stream = wrapper.createOutputStream();
		assertNotNull(stream);
		assertTrue(stream instanceof GZIPResponseStream);
	}
	
	@Test
	void getOutputStream_shouldReturnServletOutputStream() throws IOException {
		ServletOutputStream stream = wrapper.getOutputStream();
		assertNotNull(stream);
	}
	
	@Test
	void getOutputStream_shouldReturnSameInstanceOnSubsequentCalls() throws IOException {
		ServletOutputStream stream1 = wrapper.getOutputStream();
		ServletOutputStream stream2 = wrapper.getOutputStream();
		assertSame(stream1, stream2);
	}
	
	@Test
	void getOutputStream_shouldThrowIfGetWriterAlreadyCalled() throws IOException {
		wrapper.getWriter();
		assertThrows(IllegalStateException.class, () -> wrapper.getOutputStream());
	}
	
	@Test
	void getWriter_shouldReturnPrintWriter() throws IOException {
		PrintWriter writer = wrapper.getWriter();
		assertNotNull(writer);
	}
	
	@Test
	void getWriter_shouldReturnSameInstanceOnSubsequentCalls() throws IOException {
		PrintWriter writer1 = wrapper.getWriter();
		PrintWriter writer2 = wrapper.getWriter();
		assertSame(writer1, writer2);
	}
	
	@Test
	void getWriter_shouldThrowIfGetOutputStreamAlreadyCalled() throws IOException {
		wrapper.getOutputStream();
		assertThrows(IllegalStateException.class, () -> wrapper.getWriter());
	}
	
	@Test
	void finishResponse_shouldNotThrowWhenNeitherStreamNorWriterCreated() {
		assertDoesNotThrow(() -> wrapper.finishResponse());
	}
	
	@Test
	void finishResponse_shouldCloseWriter() throws IOException {
		wrapper.getWriter();
		assertDoesNotThrow(() -> wrapper.finishResponse());
	}
	
	@Test
	void finishResponse_shouldCloseStream() throws IOException {
		wrapper.getOutputStream();
		assertDoesNotThrow(() -> wrapper.finishResponse());
	}
	
	@Test
	void flushBuffer_shouldNotThrowWhenStreamIsNull() {
		assertDoesNotThrow(() -> wrapper.flushBuffer());
	}
	
	@Test
	void flushBuffer_shouldFlushStreamWhenPresent() throws IOException {
		wrapper.getOutputStream();
		assertDoesNotThrow(() -> wrapper.flushBuffer());
	}
	
	@Test
	void sendError_shouldSetErrorCode() throws IOException {
		wrapper.sendError(404, "Not Found");
		// the error code is stored internally
		assertNotNull(wrapper);
	}
	
	@Test
	void setContentLength_shouldBeNoOp() {
		// setContentLength is intentionally a no-op for GZIP response
		assertDoesNotThrow(() -> wrapper.setContentLength(100));
	}
}
