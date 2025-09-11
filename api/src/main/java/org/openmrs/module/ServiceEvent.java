/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module;

/**
 * Event object representing a service lifecycle event.
 * 
 * @since 2.8.0
 */
public class ServiceEvent {
	
	public enum Type {
		REGISTERED,
		UNREGISTERED,
		MODIFIED
	}
	
	private final Type type;
	private final ServiceReference<?> serviceReference;
	private final long timestamp;
	
	public ServiceEvent(Type type, ServiceReference<?> serviceReference) {
		this.type = type;
		this.serviceReference = serviceReference;
		this.timestamp = System.currentTimeMillis();
	}
	
	/**
	 * Get the event type
	 * 
	 * @return the event type
	 */
	public Type getType() {
		return type;
	}
	
	/**
	 * Get the service reference associated with this event
	 * 
	 * @return the service reference
	 */
	public ServiceReference<?> getServiceReference() {
		return serviceReference;
	}
	
	/**
	 * Get the event timestamp
	 * 
	 * @return the time when this event occurred
	 */
	public long getTimestamp() {
		return timestamp;
	}
	
	@Override
	public String toString() {
		return "ServiceEvent{" +
				"type=" + type +
				", serviceReference=" + serviceReference +
				", timestamp=" + timestamp +
				'}';
	}
}
