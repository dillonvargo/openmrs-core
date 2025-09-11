/**
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import org.openmrs.module.ModuleUtil;
import org.openmrs.module.ServiceEvent;
import org.openmrs.module.ServiceListener;
import org.openmrs.module.ServiceReference;
import org.openmrs.module.ServiceRegistration;
import org.openmrs.module.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementation of the service registry using concurrent data structures
 * for thread-safe service registration and discovery.
 * 
 * @since 2.8.0
 */
public class ServiceRegistryImpl implements ServiceRegistry {
	
	private static final Logger log = LoggerFactory.getLogger(ServiceRegistryImpl.class);
	
	private final Map<Class<?>, List<ServiceReference<?>>> servicesByInterface = new ConcurrentHashMap<>();
	private final Map<String, List<ServiceReference<?>>> servicesByModule = new ConcurrentHashMap<>();
	private final List<ServiceListener> listeners = new CopyOnWriteArrayList<>();
	
	@Override
	public <T> ServiceRegistration<T> registerService(Class<T> serviceInterface, T serviceImplementation,
			Map<String, Object> properties, String moduleId) {
		return registerService(serviceInterface, serviceImplementation, null, properties, moduleId);
	}
	
	@Override
	public <T> ServiceRegistration<T> registerService(Class<T> serviceInterface, T serviceImplementation,
			String version, Map<String, Object> properties, String moduleId) {
		
		if (serviceInterface == null) {
			throw new IllegalArgumentException("Service interface cannot be null");
		}
		if (serviceImplementation == null) {
			throw new IllegalArgumentException("Service implementation cannot be null");
		}
		if (moduleId == null) {
			throw new IllegalArgumentException("Module ID cannot be null");
		}
		
		ServiceReference<T> serviceRef = new ServiceReference<>(serviceInterface, serviceImplementation, 
				version, properties, moduleId);
		
		synchronized (this) {
			servicesByInterface.computeIfAbsent(serviceInterface, k -> new CopyOnWriteArrayList<>())
					.add(serviceRef);
			
			servicesByModule.computeIfAbsent(moduleId, k -> new CopyOnWriteArrayList<>())
					.add(serviceRef);
		}
		
		ServiceRegistration<T> registration = new ServiceRegistration<>(serviceRef, this);
		
		notifyListeners(new ServiceEvent(ServiceEvent.Type.REGISTERED, serviceRef));
		
		log.debug("Registered service {} from module {}", serviceInterface.getName(), moduleId);
		
		return registration;
	}
	
	@Override
	public <T> void unregisterService(ServiceRegistration<T> registration) {
		if (registration == null || registration.isUnregistered()) {
			return;
		}
		
		ServiceReference<T> serviceRef = registration.getReference();
		
		synchronized (this) {
			List<ServiceReference<?>> interfaceServices = servicesByInterface.get(serviceRef.getServiceInterface());
			if (interfaceServices != null) {
				interfaceServices.remove(serviceRef);
				if (interfaceServices.isEmpty()) {
					servicesByInterface.remove(serviceRef.getServiceInterface());
				}
			}
			
			List<ServiceReference<?>> moduleServices = servicesByModule.get(serviceRef.getModuleId());
			if (moduleServices != null) {
				moduleServices.remove(serviceRef);
				if (moduleServices.isEmpty()) {
					servicesByModule.remove(serviceRef.getModuleId());
				}
			}
		}
		
		registration.markUnregistered();
		
		notifyListeners(new ServiceEvent(ServiceEvent.Type.UNREGISTERED, serviceRef));
		
		log.debug("Unregistered service {} from module {}", 
				serviceRef.getServiceInterface().getName(), serviceRef.getModuleId());
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public <T> T getService(Class<T> serviceInterface) {
		List<ServiceReference<?>> services = servicesByInterface.get(serviceInterface);
		if (services == null || services.isEmpty()) {
			return null;
		}
		
		ServiceReference<T> serviceRef = (ServiceReference<T>) services.get(0);
		return serviceRef.getServiceImplementation();
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public <T> T getService(Class<T> serviceInterface, String version) {
		List<ServiceReference<?>> services = servicesByInterface.get(serviceInterface);
		if (services == null || services.isEmpty()) {
			return null;
		}
		
		for (ServiceReference<?> ref : services) {
			if (version == null && ref.getVersion() == null) {
				return ((ServiceReference<T>) ref).getServiceImplementation();
			}
			if (version != null && version.equals(ref.getVersion())) {
				return ((ServiceReference<T>) ref).getServiceImplementation();
			}
			if (version != null && ref.getVersion() != null && 
					ModuleUtil.compareVersion(ref.getVersion(), version) >= 0) {
				return ((ServiceReference<T>) ref).getServiceImplementation();
			}
		}
		
		return null;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public <T> List<T> getServices(Class<T> serviceInterface) {
		List<ServiceReference<?>> services = servicesByInterface.get(serviceInterface);
		if (services == null || services.isEmpty()) {
			return Collections.emptyList();
		}
		
		return services.stream()
				.map(ref -> ((ServiceReference<T>) ref).getServiceImplementation())
				.collect(Collectors.toList());
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public <T> List<ServiceReference<T>> getServiceReferences(Class<T> serviceInterface) {
		List<ServiceReference<?>> services = servicesByInterface.get(serviceInterface);
		if (services == null || services.isEmpty()) {
			return Collections.emptyList();
		}
		
		return services.stream()
				.map(ref -> (ServiceReference<T>) ref)
				.collect(Collectors.toList());
	}
	
	@Override
	public List<ServiceReference<?>> getServicesByModule(String moduleId) {
		List<ServiceReference<?>> services = servicesByModule.get(moduleId);
		return services != null ? new ArrayList<>(services) : Collections.emptyList();
	}
	
	@Override
	public void addServiceListener(ServiceListener listener) {
		if (listener != null && !listeners.contains(listener)) {
			listeners.add(listener);
		}
	}
	
	@Override
	public void removeServiceListener(ServiceListener listener) {
		listeners.remove(listener);
	}
	
	@Override
	public void clearServicesForModule(String moduleId) {
		List<ServiceReference<?>> moduleServices = servicesByModule.remove(moduleId);
		if (moduleServices != null) {
			synchronized (this) {
				for (ServiceReference<?> serviceRef : moduleServices) {
					List<ServiceReference<?>> interfaceServices = servicesByInterface.get(serviceRef.getServiceInterface());
					if (interfaceServices != null) {
						interfaceServices.remove(serviceRef);
						if (interfaceServices.isEmpty()) {
							servicesByInterface.remove(serviceRef.getServiceInterface());
						}
					}
					
					notifyListeners(new ServiceEvent(ServiceEvent.Type.UNREGISTERED, serviceRef));
				}
			}
			
			log.debug("Cleared {} services for module {}", moduleServices.size(), moduleId);
		}
	}
	
	@Override
	public void clearAllServices() {
		synchronized (this) {
			servicesByInterface.clear();
			servicesByModule.clear();
		}
		
		log.debug("Cleared all services from registry");
	}
	
	private void notifyListeners(ServiceEvent event) {
		for (ServiceListener listener : listeners) {
			try {
				switch (event.getType()) {
					case REGISTERED:
						listener.serviceRegistered(event);
						break;
					case UNREGISTERED:
						listener.serviceUnregistered(event);
						break;
					case MODIFIED:
						listener.serviceModified(event);
						break;
				}
			} catch (Exception e) {
				log.warn("Error notifying service listener", e);
			}
		}
	}
}
