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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Tests {@link GZIPResponseStream}.
 */
class GZIPResponseStreamTest {
	
	private MockHttpServletResponse mockResponse;
	
	private GZIPResponseStream stream;
	
	@BeforeEach
	void setUp() throws IOException {
		mockResponse = new MockHttpServletResponse();
		stream = new GZIPResponseStream(mockResponse);
	}
	
	@Test
	void constructor_shouldCreateOpenStream() throws IOException {
		assertFalse(stream.closed());
	}
	
	@Test
	void write_shouldWriteSingleByte() throws IOException {
		stream.write(65); // 'A'
		assertFalse(stream.closed());
	}
	
	@Test
	void write_shouldWriteByteArray() throws IOException {
		byte[] data = "Hello".getBytes(StandardCharsets.UTF_8);
		stream.write(data);
		assertFalse(stream.closed());
	}
	
	@Test
	void write_shouldWriteByteArrayWithOffset() throws IOException {
		byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
		stream.write(data, 0, 5);
		assertFalse(stream.closed());
	}
	
	@Test
	void close_shouldCompressAndWriteContent() throws IOException {
		byte[] data = "Test content for GZIP".getBytes(StandardCharsets.UTF_8);
		stream.write(data);
		stream.close();
		
		assertTrue(stream.closed());
		assertEquals("gzip", mockResponse.getHeader("Content-Encoding"));
	}
	
	@Test
	void close_shouldThrowIfAlreadyClosed() throws IOException {
		stream.close();
		assertThrows(IOException.class, () -> stream.close());
	}
	
	@Test
	void write_shouldThrowIfStreamIsClosed() throws IOException {
		stream.close();
		assertThrows(IOException.class, () -> stream.write(65));
	}
	
	@Test
	void writeByteArray_shouldThrowIfStreamIsClosed() throws IOException {
		stream.close();
		byte[] data = "test".getBytes(StandardCharsets.UTF_8);
		assertThrows(IOException.class, () -> stream.write(data, 0, data.length));
	}
	
	@Test
	void flush_shouldNotThrowOnOpenStream() throws IOException {
		stream.write("data".getBytes(StandardCharsets.UTF_8));
		assertDoesNotThrow(() -> stream.flush());
	}
	
	@Test
	void flush_shouldThrowIfStreamIsClosed() throws IOException {
		stream.close();
		assertThrows(IOException.class, () -> stream.flush());
	}
	
	@Test
	void closed_shouldReturnFalseInitially() {
		assertFalse(stream.closed());
	}
	
	@Test
	void closed_shouldReturnTrueAfterClose() throws IOException {
		stream.close();
		assertTrue(stream.closed());
	}
	
	@Test
	void reset_shouldBeNoOp() {
		assertDoesNotThrow(() -> stream.reset());
	}
	
	@Test
	void isReady_shouldThrowUnsupportedOperationException() {
		assertThrows(UnsupportedOperationException.class, () -> stream.isReady());
	}
	
	@Test
	void setWriteListener_shouldThrowUnsupportedOperationException() {
		assertThrows(UnsupportedOperationException.class, () -> stream.setWriteListener(null));
	}
}
