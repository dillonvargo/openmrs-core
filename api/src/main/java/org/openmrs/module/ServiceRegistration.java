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

import java.util.Map;

/**
 * Represents an active service registration in the service registry.
 * Provides methods to access service metadata and unregister the service.
 * 
 * @param <T> the service interface type
 * @since 2.8.0
 */
public class ServiceRegistration<T> {
	
	private final ServiceReference<T> serviceReference;
	private final ServiceRegistry registry;
	private volatile boolean unregistered = false;
	
	public ServiceRegistration(ServiceReference<T> serviceReference, ServiceRegistry registry) {
		this.serviceReference = serviceReference;
		this.registry = registry;
	}
	
	/**
	 * Get the service reference for this registration
	 * 
	 * @return the service reference
	 */
	public ServiceReference<T> getReference() {
		return serviceReference;
	}
	
	/**
	 * Get the service interface class
	 * 
	 * @return the service interface
	 */
	public Class<T> getServiceInterface() {
		return serviceReference.getServiceInterface();
	}
	
	/**
	 * Get the service implementation instance
	 * 
	 * @return the service implementation
	 */
	public T getService() {
		return serviceReference.getServiceImplementation();
	}
	
	/**
	 * Get the service version
	 * 
	 * @return the version string or null if not specified
	 */
	public String getVersion() {
		return serviceReference.getVersion();
	}
	
	/**
	 * Get the service properties
	 * 
	 * @return unmodifiable map of service properties
	 */
	public Map<String, Object> getProperties() {
		return serviceReference.getProperties();
	}
	
	/**
	 * Get the module that provided this service
	 * 
	 * @return the module identifier
	 */
	public String getModuleId() {
		return serviceReference.getModuleId();
	}
	
	/**
	 * Unregister this service from the registry
	 */
	public void unregister() {
		if (!unregistered) {
			registry.unregisterService(this);
			unregistered = true;
		}
	}
	
	/**
	 * Check if this service has been unregistered
	 * 
	 * @return true if unregistered, false otherwise
	 */
	public boolean isUnregistered() {
		return unregistered;
	}
	
	/**
	 * Mark this registration as unregistered (called by registry)
	 */
	public void markUnregistered() {
		this.unregistered = true;
	}
	
	@Override
	public String toString() {
		return "ServiceRegistration{" +
				"reference=" + serviceReference +
				", unregistered=" + unregistered +
				'}';
	}
}
