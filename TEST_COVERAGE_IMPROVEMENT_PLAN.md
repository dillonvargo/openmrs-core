# Test Coverage Improvement Plan for openmrs-core

## 1. Current State Assessment

### 1.1 Coverage Infrastructure

openmrs-core uses the following tools for test coverage measurement and reporting:

- **JaCoCo** (`pom.xml`, lines 854-870): Configured to track coverage for `org/openmrs/**` classes. The `jacoco-maven-plugin` (v0.8.13) instruments code and generates reports at `target/site/jacoco/index.html`.
- **Coveralls** (`pom.xml`, lines 872-875): Publishes coverage data to Coveralls.io. The coverage badge is visible in `README.md` (line 3).
- **SonarCloud** (`pom.xml`, lines 1164-1168): Provides code quality analysis via the `sonar-cloud` profile with organization `openmrs` at `https://sonarcloud.io`.

### 1.2 Test Profiles

| Profile | Location | Purpose |
|---------|----------|---------|
| `integration-test` | `pom.xml` lines 1072-1116 | Runs `**/*IT.java` and `**/*DatabaseIT.java` tests in separate executions |
| `sonar` | `pom.xml` lines 1118-1162 | Activates JaCoCo with SonarQube listeners for detailed coverage |
| `skip-default-test` | `pom.xml` lines 1053-1070 | Allows skipping unit tests during build |

### 1.3 Test Conventions (enforced by `OpenmrsTestsTest.java`)

- Test classes **must** end with `Test`, `IT`, or `PT` (line 120)
- Test methods **must** start with `should` or contain `_should` (lines 67-84)
- Methods starting with `should` **must** have a `@Test` annotation (lines 93-106)
- All new tests **must** use JUnit 5 (lines 138-163); JUnit 4 is only allowed for three legacy compatibility test classes

### 1.4 Existing Test Exclusions (`api/pom.xml`, lines 332-342)

- `org/openmrs/test/*` - Test infrastructure classes (not actual tests)
- `**/notification/MessageServiceTest.java` - Excluded because it requires port 25 and slows the build

### 1.5 Existing Integration Tests

The following integration test files currently exist:

| File | Purpose |
|------|---------|
| `ConceptIT.java` | Concept domain integration tests |
| `ModuleUtilIT.java` | Module utility integration tests |
| `S3StorageServiceIT.java` | S3 storage service integration tests |
| `DatabaseIT.java` | Database utility integration tests |
| `DatabaseUpdaterDatabaseIT.java` | Database updater integration tests |
| `Database1_9_7UpgradeIT.java` | Version-specific upgrade integration tests |
| `ValidateHibernateMappingsDatabaseIT.java` | Hibernate mapping validation |
| `ChangeLogDetectiveDatabaseIT.java` | Liquibase changelog detection tests |
| `InsertWithUuidDataChangeDatabaseIT.java` | Custom Liquibase change integration tests |
| `DatabaseDetectiveIT.java` (web) | Web-layer database detection tests |

---

## 2. Identifying Coverage Gaps

### 2.1 Generating JaCoCo Reports

Run the following command to generate a local coverage report:

```bash
cd openmrs-core
mvn clean test jacoco:report
```

The HTML report is generated at `target/site/jacoco/index.html` for each module (e.g., `api/target/site/jacoco/index.html`). Open it in a browser to inspect per-package and per-class line and branch coverage.

To generate a report with the `sonar` profile (includes SonarQube listeners):

```bash
mvn clean test -Psonar jacoco:report
```

### 2.2 Using SonarCloud

Navigate to the SonarCloud dashboard for the `openmrs` organization to identify:

- **Uncovered lines**: Filter by "New Code" or "Overall Code" to find classes with low line coverage.
- **Uncovered branches**: Look for conditional logic (if/else, switch, try/catch) that lacks branch coverage.
- **Cognitive complexity hotspots**: High-complexity methods that lack tests are the highest-risk areas.

### 2.3 Monitoring Coveralls

The Coveralls badge in `README.md` provides a quick indicator of overall coverage percentage. Use the Coveralls dashboard to:

- Track coverage trends over time
- Identify which files had coverage decreases in recent PRs
- Set minimum coverage thresholds for new PRs

### 2.4 Service-Level Coverage Audit

Cross-reference service interfaces against their test classes to find gaps:

| Service Interface | Test File Exists? | Notes |
|-------------------|-------------------|-------|
| `AdministrationService` | Yes (`AdministrationServiceTest` + `UnitTest`) | Has both integration and unit test |
| `CohortService` | Yes (`CohortServiceTest`) | |
| `ConceptService` | Yes (`ConceptServiceTest`) | |
| `ConditionService` | No dedicated test file | **Gap: needs tests** |
| `DatatypeService` | Yes (`DatatypeServiceTest`) | |
| `DiagnosisService` | No dedicated test file | **Gap: needs tests** |
| `EncounterService` | Yes (`EncounterServiceTest`) | |
| `FormService` | Yes (`FormServiceTest`) | |
| `LocationService` | Yes (`LocationServiceTest`) | |
| `MedicationDispenseService` | Yes (`MedicationDispenseServiceTest`) | |
| `ObsService` | Yes (`ObsServiceTest`) | |
| `OrderService` | Yes (`OrderServiceTest`) | |
| `OrderSetService` | Yes (`OrderSetServiceTest`) | |
| `PatientService` | Yes (`PatientServiceTest` + `AllergyTest`) | |
| `PersonService` | Yes (`PersonServiceTest`) | Has known AOP coverage gap |
| `ProgramWorkflowService` | Yes (`ProgramWorkflowServiceTest` + `UnitTest`) | |
| `ProviderService` | Yes (`ProviderServiceTest`) | |
| `SerializationService` | No dedicated test file | **Gap: needs tests** |
| `StorageService` | Partial (`S3StorageServiceIT`) | Only IT, no unit test |
| `UserService` | Yes (`UserServiceTest`) | |
| `VisitService` | Yes (`VisitServiceTest`) | |

**DAO-Level Gaps** - The following Hibernate DAO classes have no corresponding test:

| DAO Class | Has Test? |
|-----------|-----------|
| `HibernateCohortDAO` | No |
| `HibernateContextDAO` | No |
| `HibernateDatatypeDAO` | No |
| `HibernateEncounterDAO` | No |
| `HibernateOrderSetDAO` | No |
| `HibernateProgramWorkflowDAO` | No |
| `HibernateSerializedObjectDAO` | No |
| `HibernateUserDAO` | No |
| `HibernateVisitDAO` | No |

---

## 3. Known Issues and Action Items

### 3.1 AOP-Related Coverage Gap (TRUNK-5151)

**Problem**: In `PersonServiceTest.java` (lines 1750-1796), the `voidRelationship()` method shows low coverage because `BaseVoidHandler` executes via AOP *before* the method body runs. By the time `voidRelationship()` is entered, `relationship.getVoided()` is already `true`, so the conditional logic inside the method body is never fully exercised.

**Action Items**:

1. **Write a unit test that bypasses AOP**: Create a test in a new file `PersonServiceUnitTest.java` that directly instantiates `PersonServiceImpl` (without Spring AOP proxying) and calls `voidRelationship()` on it. This tests the method body in isolation:

   ```java
   @ExtendWith(MockitoExtension.class)
   class PersonServiceUnitTest {
       @Mock private PersonDAO dao;
       @InjectMocks private PersonServiceImpl personService;

       @Test
       void voidRelationship_shouldSetVoidFieldsWhenRelationshipIsNotAlreadyVoided() {
           Relationship relationship = new Relationship();
           relationship.setVoided(false);
           personService.voidRelationship(relationship, "test reason");
           // assert voided fields are set correctly
       }
   }
   ```

2. **Audit other void/retire/unvoid/unretire methods** across all services for the same AOP pattern. Any method where a `Base*Handler` runs via AOP before the method body will exhibit the same coverage gap. Document findings and apply the same unit-test-without-AOP approach.

3. **Track resolution**: Update the TODO comments in `PersonServiceTest.java` with a reference to the unit test file once created, and close TRUNK-5151 when all affected methods are covered.

### 3.2 Excluded `MessageServiceTest`

**Problem**: `**/notification/MessageServiceTest.java` is excluded from the default test run because it requires port 25 (an SMTP server).

**Action Items**:

1. **Evaluate refactoring to use a mock SMTP server**: Libraries like [GreenMail](https://greenmail-mail-test.github.io/) can provide an in-memory SMTP server for testing. Refactor `MessageServiceTest` to start GreenMail on a random port before each test.
2. **If refactoring is not feasible**: Convert the test to an integration test by renaming it to `MessageServiceIT.java` so it runs under the `integration-test` profile rather than being excluded entirely. This ensures it is still executed in CI when the integration-test profile is active.

### 3.3 Excluded `org/openmrs/test/*`

These are test infrastructure/utility classes and are correctly excluded. No action needed.

---

## 4. Expanding Integration Tests

### 4.1 Module Loading and Lifecycle Management

**Current state**: Only `ModuleUtilIT.java` exists. The module framework (`ModuleFactory`, `ModuleClassLoader`, `ModuleFileParser`) is critical infrastructure with limited integration test coverage.

**Recommended new integration tests**:

| Test File | What to Test |
|-----------|-------------|
| `ModuleFactoryIT.java` | Module loading, starting, stopping, and unloading lifecycle. Verify that `ModuleActivator` hooks (`willStart`, `started`, `willStop`, `stopped`) are called in the correct order. |
| `ModuleClassLoaderIT.java` | Class isolation between modules, resource loading from module JARs, and class visibility rules. |
| `ModuleFileParserIT.java` | Parsing of `.omod` files including `config.xml`, required modules, and conditional resources. |

### 4.2 Database Migrations

**Current state**: Several `*DatabaseIT.java` tests exist for Liquibase changelog validation and specific upgrade paths.

**Recommended additions**:

| Test File | What to Test |
|-----------|-------------|
| `LiquibaseChangeLogIT.java` | Validate that all Liquibase changesets in `api/src/main/resources/org/openmrs/liquibase/` can be applied to a fresh database without errors. |
| `DatabaseUpgradePathIT.java` | Test upgrade paths between major versions (e.g., 2.3 to 2.4, 2.4 to 2.5) by applying sequential changelogs and verifying schema state. |
| `DatabaseRollbackIT.java` | Verify that changesets with rollback support can be rolled back cleanly. |

### 4.3 Cross-Service Interactions

**Recommended new integration tests**:

| Test File | What to Test |
|-----------|-------------|
| `PatientEncounterIT.java` | Creating a patient, then creating encounters and observations for that patient. Verify cascading behavior and data integrity across `PatientService`, `EncounterService`, and `ObsService`. |
| `OrderWorkflowIT.java` | Full order lifecycle: create a drug order, discontinue it, revise it. Verify interactions between `OrderService`, `ConceptService`, and `EncounterService`. |
| `UserAuthorizationIT.java` | Test that privilege checks work correctly across services: create a user with limited roles, then verify that service methods correctly enforce `@Authorized` annotations. |

---

## 5. Leveraging Existing Tools

### 5.1 Running Tests with the `sonar` Profile

```bash
# Run tests with JaCoCo + SonarQube listeners
mvn clean test -Psonar

# Generate the JaCoCo HTML report
mvn jacoco:report -Psonar

# Push results to SonarCloud (requires SONAR_TOKEN)
mvn sonar:sonar -Psonar-cloud -Dsonar.token=$SONAR_TOKEN
```

### 5.2 Running Integration Tests

```bash
# Run integration tests only (skips unit tests)
mvn test -Pintegration-test,skip-default-test

# Run both unit and integration tests
mvn test -Pintegration-test
```

### 5.3 Generating a Coverage Diff for a PR

Before submitting a PR, compare coverage against the base branch:

```bash
# On your feature branch
mvn clean test jacoco:report
# Save api/target/site/jacoco/index.html for comparison

# On the base branch
git stash && git checkout master
mvn clean test jacoco:report
# Compare the two reports
```

### 5.4 Coveralls Integration

Coveralls is triggered automatically in CI. To run it locally (requires `COVERALLS_REPO_TOKEN`):

```bash
mvn clean test jacoco:report coveralls:report -DrepoToken=$COVERALLS_REPO_TOKEN
```

### 5.5 SonarCloud Analysis

Use the SonarCloud dashboard to:

1. Navigate to the project's "Measures" tab and filter by "Coverage"
2. Sort files by "Lines to Cover" descending to find files with the most untested code
3. Use the "Issues" tab filtered by "Bug" and "Code Smell" to find testable quality issues
4. Review the "New Code" period to ensure new changes maintain or improve coverage

---

## 6. Following Test Conventions

All new tests must adhere to these rules (enforced by `OpenmrsTestsTest.java`):

### 6.1 JUnit 5 Only

```java
// CORRECT - JUnit 5
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// INCORRECT - JUnit 4 (will fail OpenmrsTestsTest)
import org.junit.Test;
import org.junit.runner.RunWith;
```

### 6.2 Naming Conventions

```java
// CORRECT - class name ends with Test, IT, or PT
public class ConditionServiceTest { ... }
public class ModuleFactoryIT { ... }

// CORRECT - method names start with "should" or contain "_should"
@Test
public void shouldReturnNullWhenConditionNotFound() { ... }

@Test
public void getCondition_shouldReturnNullWhenNotFound() { ... }

// INCORRECT - will fail OpenmrsTestsTest
@Test
public void testGetCondition() { ... }
```

### 6.3 Test Base Classes

- **`BaseContextSensitiveTest`**: For tests that need the full Spring context and an in-memory database. Use for service-level integration tests.
- **`BaseContextMockTest`**: For tests that need a mocked Spring context. Lighter weight than `BaseContextSensitiveTest`.
- **No base class + `@ExtendWith(MockitoExtension.class)`**: For pure unit tests that mock all dependencies. Preferred for testing service implementation logic in isolation.

### 6.4 Mockito Usage

Use Mockito strategically to isolate the unit under test:

```java
@ExtendWith(MockitoExtension.class)
class DiagnosisServiceImplTest {

    @Mock
    private DiagnosisDAO diagnosisDAO;

    @Mock
    private EncounterService encounterService;

    @InjectMocks
    private DiagnosisServiceImpl diagnosisService;

    @Test
    void shouldReturnDiagnosisByUuid() {
        Diagnosis expected = new Diagnosis();
        when(diagnosisDAO.getDiagnosisByUuid("uuid")).thenReturn(expected);

        Diagnosis result = diagnosisService.getDiagnosisByUuid("uuid");

        assertThat(result, is(expected));
        verify(diagnosisDAO).getDiagnosisByUuid("uuid");
    }
}
```

---

## 7. Prioritized Implementation Plan

### Phase 1: Quick Wins (1-2 weeks)

**Goal**: Address missing test files for services that have no test coverage at all.

| Priority | Task | Rationale |
|----------|------|-----------|
| P0 | Create `ConditionServiceTest.java` | Service has no tests |
| P0 | Create `DiagnosisServiceTest.java` | Service has no tests |
| P0 | Create `SerializationServiceTest.java` | Service has no tests |
| P1 | Create `StorageServiceTest.java` (unit) | Only has IT, no unit tests |
| P1 | Add unit tests for `PersonServiceImpl.voidRelationship` bypassing AOP (TRUNK-5151) | Known coverage gap with documented ticket |

### Phase 2: DAO Layer Coverage (2-3 weeks)

**Goal**: Add tests for untested Hibernate DAO classes.

| Priority | Task | Rationale |
|----------|------|-----------|
| P1 | Create `HibernateCohortDAOTest.java` | No DAO test |
| P1 | Create `HibernateEncounterDAOTest.java` | No DAO test, high-traffic DAO |
| P1 | Create `HibernateUserDAOTest.java` | No DAO test, security-critical |
| P1 | Create `HibernateVisitDAOTest.java` | No DAO test |
| P2 | Create `HibernateContextDAOTest.java` | No DAO test |
| P2 | Create `HibernateDatatypeDAOTest.java` | No DAO test |
| P2 | Create `HibernateOrderSetDAOTest.java` | No DAO test |
| P2 | Create `HibernateProgramWorkflowDAOTest.java` | No DAO test |
| P2 | Create `HibernateSerializedObjectDAOTest.java` | No DAO test |

### Phase 3: AOP Coverage Audit (1-2 weeks)

**Goal**: Systematically address the AOP-handler coverage pattern across all services.

| Priority | Task |
|----------|------|
| P1 | Audit all `void*`, `retire*`, `unvoid*`, `unretire*` methods across services for AOP coverage gaps |
| P1 | Create `*ServiceUnitTest.java` files (using Mockito, no Spring context) for services where AOP handlers mask coverage |
| P2 | Document which methods are affected and link to TRUNK-5151 |

### Phase 4: Integration Test Expansion (3-4 weeks)

**Goal**: Add integration tests for critical cross-cutting workflows.

| Priority | Task |
|----------|------|
| P1 | Create `ModuleFactoryIT.java` for module lifecycle tests |
| P1 | Create `PatientEncounterIT.java` for cross-service patient workflow |
| P2 | Create `OrderWorkflowIT.java` for order lifecycle |
| P2 | Create `UserAuthorizationIT.java` for privilege enforcement |
| P2 | Create `LiquibaseChangeLogIT.java` for changelog validation |
| P3 | Refactor `MessageServiceTest` to use GreenMail or convert to IT |

### Phase 5: Web Layer and Utility Coverage (2-3 weeks)

**Goal**: Improve coverage for the web module and utility classes.

| Priority | Task |
|----------|------|
| P2 | Add tests for web filters (`GZIPFilter`, `OpenmrsFilter`, `CookieClearingFilter`) |
| P2 | Add tests for `InitializationFilter` error handling paths |
| P2 | Add tests for `UpdateFilter` upgrade scenarios |
| P3 | Add tests for utility classes in `org.openmrs.util` (e.g., `DatabaseUtil`, `FormUtil`, `HttpClient`) |
| P3 | Add tests for `ModuleClassLoader` edge cases |

### Phase 6: Ongoing Coverage Maintenance

| Task | Frequency |
|------|-----------|
| Review SonarCloud dashboard for coverage regressions | Weekly |
| Enforce minimum coverage on new PRs via Coveralls checks | Per PR |
| Run `mvn test -Psonar jacoco:report` locally before submitting PRs | Per PR |
| Review and update this plan as coverage targets are met | Monthly |

---

## 8. Coverage Targets

| Metric | Current (Approximate) | Target |
|--------|----------------------|--------|
| Overall line coverage | Check Coveralls badge | 80%+ |
| Branch coverage | Check SonarCloud | 70%+ |
| New code coverage (per PR) | Varies | 80%+ |
| Critical services (Patient, Order, Encounter, User) | Varies | 90%+ |

---

## 9. Summary

This plan provides a structured, prioritized approach to improving test coverage in openmrs-core. The key principles are:

1. **Start with zero-coverage gaps** - Services and DAOs with no tests at all represent the highest risk
2. **Address known issues** - The AOP coverage gap (TRUNK-5151) affects multiple services and should be systematically resolved
3. **Expand integration tests** - Module lifecycle, database migrations, and cross-service workflows need integration test coverage
4. **Use existing tools** - JaCoCo, Coveralls, and SonarCloud provide the data needed to identify and track coverage improvements
5. **Follow conventions** - All new tests must use JUnit 5, follow naming conventions, and use Mockito for isolation where appropriate
