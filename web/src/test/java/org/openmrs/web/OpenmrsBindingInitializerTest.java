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

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.beans.PropertyEditor;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openmrs.Cohort;
import org.openmrs.Concept;
import org.openmrs.ConceptAnswer;
import org.openmrs.ConceptAttributeType;
import org.openmrs.ConceptClass;
import org.openmrs.ConceptDatatype;
import org.openmrs.ConceptMapType;
import org.openmrs.ConceptName;
import org.openmrs.ConceptNumeric;
import org.openmrs.ConceptReferenceTerm;
import org.openmrs.ConceptSource;
import org.openmrs.Drug;
import org.openmrs.Encounter;
import org.openmrs.Form;
import org.openmrs.Location;
import org.openmrs.LocationAttributeType;
import org.openmrs.LocationTag;
import org.openmrs.Order;
import org.openmrs.Patient;
import org.openmrs.PatientIdentifierType;
import org.openmrs.Person;
import org.openmrs.PersonAttribute;
import org.openmrs.PersonAttributeType;
import org.openmrs.Privilege;
import org.openmrs.Program;
import org.openmrs.ProgramWorkflow;
import org.openmrs.ProgramWorkflowState;
import org.openmrs.Provider;
import org.openmrs.Role;
import org.openmrs.User;
import org.openmrs.Visit;
import org.openmrs.VisitType;
import org.openmrs.web.test.jupiter.BaseWebContextSensitiveTest;
import org.springframework.web.bind.WebDataBinder;

/**
 * Tests {@link OpenmrsBindingInitializer}.
 */
public class OpenmrsBindingInitializerTest extends BaseWebContextSensitiveTest {
	
	private OpenmrsBindingInitializer initializer;
	
	private WebDataBinder binder;
	
	@BeforeEach
	void setUp() {
		initializer = new OpenmrsBindingInitializer();
		binder = new WebDataBinder(null);
		initializer.initBinder(binder);
	}
	
	@Test
	void initBinder_shouldRegisterCohortEditor() {
		assertEditorRegistered(Cohort.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptEditor() {
		assertEditorRegistered(Concept.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptAnswerEditor() {
		assertEditorRegistered(ConceptAnswer.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptClassEditor() {
		assertEditorRegistered(ConceptClass.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptDatatypeEditor() {
		assertEditorRegistered(ConceptDatatype.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptNameEditor() {
		assertEditorRegistered(ConceptName.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptNumericEditor() {
		assertEditorRegistered(ConceptNumeric.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptSourceEditor() {
		assertEditorRegistered(ConceptSource.class);
	}
	
	@Test
	void initBinder_shouldRegisterDrugEditor() {
		assertEditorRegistered(Drug.class);
	}
	
	@Test
	void initBinder_shouldRegisterEncounterEditor() {
		assertEditorRegistered(Encounter.class);
	}
	
	@Test
	void initBinder_shouldRegisterFormEditor() {
		assertEditorRegistered(Form.class);
	}
	
	@Test
	void initBinder_shouldRegisterLocationEditor() {
		assertEditorRegistered(Location.class);
	}
	
	@Test
	void initBinder_shouldRegisterLocationTagEditor() {
		assertEditorRegistered(LocationTag.class);
	}
	
	@Test
	void initBinder_shouldRegisterLocationAttributeTypeEditor() {
		assertEditorRegistered(LocationAttributeType.class);
	}
	
	@Test
	void initBinder_shouldRegisterOrderEditor() {
		assertEditorRegistered(Order.class);
	}
	
	@Test
	void initBinder_shouldRegisterPatientEditor() {
		assertEditorRegistered(Patient.class);
	}
	
	@Test
	void initBinder_shouldRegisterPatientIdentifierTypeEditor() {
		assertEditorRegistered(PatientIdentifierType.class);
	}
	
	@Test
	void initBinder_shouldRegisterPersonAttributeEditor() {
		assertEditorRegistered(PersonAttribute.class);
	}
	
	@Test
	void initBinder_shouldRegisterPersonAttributeTypeEditor() {
		assertEditorRegistered(PersonAttributeType.class);
	}
	
	@Test
	void initBinder_shouldRegisterPersonEditor() {
		assertEditorRegistered(Person.class);
	}
	
	@Test
	void initBinder_shouldRegisterPrivilegeEditor() {
		assertEditorRegistered(Privilege.class);
	}
	
	@Test
	void initBinder_shouldRegisterProgramEditor() {
		assertEditorRegistered(Program.class);
	}
	
	@Test
	void initBinder_shouldRegisterProgramWorkflowEditor() {
		assertEditorRegistered(ProgramWorkflow.class);
	}
	
	@Test
	void initBinder_shouldRegisterProgramWorkflowStateEditor() {
		assertEditorRegistered(ProgramWorkflowState.class);
	}
	
	@Test
	void initBinder_shouldRegisterProviderEditor() {
		assertEditorRegistered(Provider.class);
	}
	
	@Test
	void initBinder_shouldRegisterRoleEditor() {
		assertEditorRegistered(Role.class);
	}
	
	@Test
	void initBinder_shouldRegisterUserEditor() {
		assertEditorRegistered(User.class);
	}
	
	@Test
	void initBinder_shouldRegisterIntegerEditor() {
		assertEditorRegistered(Integer.class);
	}
	
	@Test
	void initBinder_shouldRegisterDateEditor() {
		assertEditorRegistered(Date.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptMapTypeEditor() {
		assertEditorRegistered(ConceptMapType.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptReferenceTermEditor() {
		assertEditorRegistered(ConceptReferenceTerm.class);
	}
	
	@Test
	void initBinder_shouldRegisterConceptAttributeTypeEditor() {
		assertEditorRegistered(ConceptAttributeType.class);
	}
	
	@Test
	void initBinder_shouldRegisterVisitTypeEditor() {
		assertEditorRegistered(VisitType.class);
	}
	
	@Test
	void initBinder_shouldRegisterVisitEditor() {
		assertEditorRegistered(Visit.class);
	}
	
	private void assertEditorRegistered(Class<?> type) {
		PropertyEditor editor = binder.findCustomEditor(type, null);
		assertNotNull(editor, "Expected a custom editor to be registered for " + type.getSimpleName());
	}
}
