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

import java.util.Collections;
import java.util.Map;

/**
 * Holds metadata about a registered service including interface, implementation,
 * version, properties, and providing module.
 * 
 * @param <T> the service interface type
 * @since 2.8.0
 */
public class ServiceReference<T> {
	
	private final Class<T> serviceInterface;
	private final T serviceImplementation;
	private final String version;
	private final Map<String, Object> properties;
	private final String moduleId;
	private final long registrationTime;
	
	public ServiceReference(Class<T> serviceInterface, T serviceImplementation, String version,
			Map<String, Object> properties, String moduleId) {
		this.serviceInterface = serviceInterface;
		this.serviceImplementation = serviceImplementation;
		this.version = version;
		this.properties = properties != null ? Collections.unmodifiableMap(properties) : Collections.emptyMap();
		this.moduleId = moduleId;
		this.registrationTime = System.currentTimeMillis();
	}
	
	/**
	 * Get the service interface class
	 * 
	 * @return the service interface
	 */
	public Class<T> getServiceInterface() {
		return serviceInterface;
	}
	
	/**
	 * Get the service implementation instance
	 * 
	 * @return the service implementation
	 */
	public T getServiceImplementation() {
		return serviceImplementation;
	}
	
	/**
	 * Get the service version
	 * 
	 * @return the version string or null if not specified
	 */
	public String getVersion() {
		return version;
	}
	
	/**
	 * Get the service properties
	 * 
	 * @return unmodifiable map of service properties
	 */
	public Map<String, Object> getProperties() {
		return properties;
	}
	
	/**
	 * Get a specific property value
	 * 
	 * @param key the property key
	 * @return the property value or null if not found
	 */
	public Object getProperty(String key) {
		return properties.get(key);
	}
	
	/**
	 * Get the module that provided this service
	 * 
	 * @return the module identifier
	 */
	public String getModuleId() {
		return moduleId;
	}
	
	/**
	 * Get the registration timestamp
	 * 
	 * @return the time when this service was registered
	 */
	public long getRegistrationTime() {
		return registrationTime;
	}
	
	@Override
	public String toString() {
		return "ServiceReference{" +
				"interface=" + serviceInterface.getName() +
				", version=" + version +
				", module=" + moduleId +
				'}';
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null || getClass() != obj.getClass()) return false;
		
		ServiceReference<?> that = (ServiceReference<?>) obj;
		return serviceInterface.equals(that.serviceInterface) &&
				serviceImplementation.equals(that.serviceImplementation) &&
				(moduleId != null ? moduleId.equals(that.moduleId) : that.moduleId == null);
	}
	
	@Override
	public int hashCode() {
		int result = serviceInterface.hashCode();
		result = 31 * result + serviceImplementation.hashCode();
		result = 31 * result + (moduleId != null ? moduleId.hashCode() : 0);
		return result;
	}
}
