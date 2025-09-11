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

import java.util.List;
import java.util.Map;

/**
 * OSGi-like service registry interface for managing module services.
 * Provides methods for service registration, discovery, and lifecycle management.
 * 
 * @since 2.8.0
 */
public interface ServiceRegistry {
	
	/**
	 * Register a service with the registry
	 * 
	 * @param serviceInterface the service interface class
	 * @param serviceImplementation the service implementation instance
	 * @param properties optional service properties
	 * @param moduleId the module providing this service
	 * @return ServiceRegistration for managing this registration
	 */
	<T> ServiceRegistration<T> registerService(Class<T> serviceInterface, T serviceImplementation, 
			Map<String, Object> properties, String moduleId);
	
	/**
	 * Register a service with version information
	 * 
	 * @param serviceInterface the service interface class
	 * @param serviceImplementation the service implementation instance
	 * @param version the service version
	 * @param properties optional service properties
	 * @param moduleId the module providing this service
	 * @return ServiceRegistration for managing this registration
	 */
	<T> ServiceRegistration<T> registerService(Class<T> serviceInterface, T serviceImplementation, 
			String version, Map<String, Object> properties, String moduleId);
	
	/**
	 * Unregister a service from the registry
	 * 
	 * @param registration the service registration to remove
	 */
	<T> void unregisterService(ServiceRegistration<T> registration);
	
	/**
	 * Get a service by interface type
	 * 
	 * @param serviceInterface the service interface class
	 * @return the service instance or null if not found
	 */
	<T> T getService(Class<T> serviceInterface);
	
	/**
	 * Get a service by interface type and version
	 * 
	 * @param serviceInterface the service interface class
	 * @param version the required service version
	 * @return the service instance or null if not found
	 */
	<T> T getService(Class<T> serviceInterface, String version);
	
	/**
	 * Get all services of a given type
	 * 
	 * @param serviceInterface the service interface class
	 * @return list of all registered services of this type
	 */
	<T> List<T> getServices(Class<T> serviceInterface);
	
	/**
	 * Get all service references for a given type
	 * 
	 * @param serviceInterface the service interface class
	 * @return list of service references
	 */
	<T> List<ServiceReference<T>> getServiceReferences(Class<T> serviceInterface);
	
	/**
	 * Get all services provided by a specific module
	 * 
	 * @param moduleId the module identifier
	 * @return list of service references provided by the module
	 */
	List<ServiceReference<?>> getServicesByModule(String moduleId);
	
	/**
	 * Add a service listener to receive service lifecycle events
	 * 
	 * @param listener the service listener
	 */
	void addServiceListener(ServiceListener listener);
	
	/**
	 * Remove a service listener
	 * 
	 * @param listener the service listener to remove
	 */
	void removeServiceListener(ServiceListener listener);
	
	/**
	 * Clear all services for a specific module
	 * 
	 * @param moduleId the module identifier
	 */
	void clearServicesForModule(String moduleId);
	
	/**
	 * Clear all registered services
	 */
	void clearAllServices();
}
