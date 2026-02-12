# OpenMRS Core Testing Improvement Plan

## Executive Summary

This plan addresses four identified areas of testing improvement in the OpenMRS Core codebase: low coverage in AOP-handled methods, disabled tests that need fixing, missing assertion validation in the test meta-checker, and general coverage gaps. The goal is to increase test reliability, reduce dead test code, and enforce higher quality standards across the test suite.

## Current State

- **Coverage tooling**: JaCoCo 0.8.13 (configured in root `pom.xml`, lines 854-870) with Coveralls reporting (lines 872-875)
- **Test quality enforcement**: `OpenmrsTestsTest.java` enforces naming conventions (`should`-prefixed methods), `@Test` annotation presence, class naming (`*Test`), and JUnit 5 usage
- **Disabled tests**: 40+ `@Disabled` annotations across 21 test files in the `api` module
- **Known JIRA tickets**: TRUNK-5151 (AOP void coverage), TRUNK-1956 (encounter paging tests), TRUNK-4772, TRUNK-3945, TRUNK-4212, TRUNK-4704, TRUNK-5153, TRUNK-6083, RA-543

---

## Priority 1: Missing Assertion Validation Check (High Impact, Low Effort)

### Problem

The class-level Javadoc in `api/src/test/java/org/openmrs/OpenmrsTestsTest.java` (lines 39-42) contains a TODO:

> TODO: add unit test to make sure all tests have a call to `assert*` in them. This would help prevent people from making tests that just print results to the screen.

Without this check, test methods can exist that execute code but never verify behavior, giving false confidence in coverage numbers.

### Action Items

| # | Task | File(s) | Details |
|---|------|---------|---------|
| 1 | Add `shouldHaveAtLeastOneAssertionOrVerification` test method | `api/src/test/java/org/openmrs/OpenmrsTestsTest.java` | Scan all `@Test`-annotated methods for calls to `assert*`, `verify*`, `assertThat`, `assertThrows`, or `expectedException`. Use bytecode analysis or source scanning to detect assertion presence. |
| 2 | Handle known assertion patterns | Same file | Account for: JUnit 5 `assertAll`, `assertThrows`, `assertDoesNotThrow`; Hamcrest `assertThat`; Mockito `verify`; Spring `MockMvc` result matchers. |
| 3 | Create allowlist for legitimate exceptions | Same file | Some test methods may intentionally test that no exception is thrown (execution-only tests). Provide a mechanism (e.g., a custom annotation `@NoAssertionNeeded`) for such cases. |
| 4 | Remove the TODO comment | Same file, line 39 | Replace with a reference to the new test method. |

### Proposed Implementation Approach

```java
@Test
public void shouldHaveAtLeastOneAssertionOrVerification() {
    Set<String> assertionPatterns = Set.of(
        "assert", "verify", "expect", "should", "fail("
    );

    List<String> violatingMethods = new ArrayList<>();

    for (Class<?> currentClass : getTestClasses()) {
        for (Method method : currentClass.getDeclaredMethods()) {
            if (method.getAnnotation(Test.class) == null
                && method.getAnnotation(org.junit.Test.class) == null) {
                continue;
            }
            // Use source-file scanning or annotation-based approach
            // to detect assertion calls within the method body.
            // Bytecode inspection via ASM or similar library is
            // the most reliable approach.
        }
    }

    assertThat("Test methods without assertions found", violatingMethods, is(empty()));
}
```

**Recommended approach**: Use ASM bytecode analysis (already available as a transitive dependency through Spring) to inspect method bodies for invocations of assertion methods. This is more reliable than source-file text scanning and works regardless of code formatting.

**Alternative simpler approach**: Parse the `.java` source files alongside the compiled classes, scanning for `assert`, `verify`, `fail(`, and `assertThat` string patterns in method bodies. Less robust but simpler to implement.

### Dependencies / Blockers

- None. This is self-contained within the existing test infrastructure.

### Timeline Estimate

- **2-3 days** for implementation, testing, and handling edge cases

### Success Metrics

- New test in `OpenmrsTestsTest` passes on CI
- Zero false positives (no legitimate tests flagged)
- Any existing assertion-less tests are either fixed or annotated with justification

---

## Priority 2: Disabled Tests That Need Fixing (High Impact, Medium Effort)

### Problem

There are 40+ `@Disabled` test annotations across 21 files. These represent untested code paths and reduce effective coverage. Some have been disabled for years with references to JIRA tickets that may already be resolved.

### Complete Inventory of Disabled Tests

#### Tier A: Tests with referenced tickets that may be resolvable

| File | Test Method | Ticket | Lines |
|------|-------------|--------|-------|
| `EncounterServiceTest.java` | `getEncounters_shouldGetAllTheUniqueEncountersThatMatchTheSpecifiedParameterValues` | TRUNK-1956 | 1923-1928 |
| `EncounterServiceTest.java` | `getEncounters_shouldNotReturnVoidedEncountersIfIncludeVoidedIsSetToTrue` | TRUNK-1956 | 1936-1941 |
| `OrderServiceTest.java` | 3 tests | TRUNK-4772 | 1624, 1678, 1777 |
| `HL7ServiceTest.java` | 2 tests | TRUNK-3945 | 193, 241 |
| `SchedulerServiceTest.java` | Entire class | TRUNK-4212 | 39 |
| `SerializedObjectDAOTest.java` | Entire class | TRUNK-4704 | 33 |
| `ProviderEditorTest.java` | 1 test | TRUNK-5153 | 37 |
| `UserServiceTest.java` | 1 test | TRUNK-6083 | 726 |

#### Tier B: Tests without tickets or with external tickets

| File | Test Method | Ticket | Lines |
|------|-------------|--------|-------|
| `PersonNameValidatorTest.java` | 8 tests (leading/trailing space validation) | RA-543 | 760, 774, 788, 802, 816, 830, 844, 858 |
| `ConceptReferenceTermValidatorTest.java` | 3 tests (name validation) | None | 116, 132, 147 |
| `AdministrationServiceTest.java` | 4 tests | None | 147, 161, 180, 433 |
| `UserServiceTest.java` | 1 test | None | 681 |
| `ConceptServiceTest.java` | 1 test | None | 2860 |
| `ConceptDAOTest.java` | 2 tests | None | 165, 191 |
| `OpenmrsServiceTest.java` | 1 test | None | 43 |
| `ObsBehaviorTest.java` | 1 test | None | 58 |

#### Tier C: Utility/tooling classes (intentionally disabled)

| File | Notes |
|------|-------|
| `ModuleUtilIT.java` | 3 integration tests - may need module framework |
| `ModuleTestSuite.java` | Test suite class - commented out |
| `CreateInitialDataSet.java` | Utility, not a real test |
| `CreateConceptDictionaryDataSet.java` | Utility, not a real test |
| `CreateCoreUuids.java` | Utility, not a real test |
| `PatientDAOTest.java` | "Designated for manual runs" |
| `VisitValidatorTest.java` | 1 test |

### Action Items

| # | Task | Details |
|---|------|---------|
| 1 | Triage JIRA tickets | Check each referenced ticket (TRUNK-1956, TRUNK-4772, TRUNK-3945, TRUNK-4212, TRUNK-4704, TRUNK-5153, TRUNK-6083, RA-543) for current status. Determine if the underlying issues have been fixed. |
| 2 | Fix Tier A EncounterService tests (TRUNK-1956) | The two disabled tests in `EncounterServiceTest.java` use `getEncounters(String, int, int, boolean)`. Investigate whether the paging logic has been fixed since the ticket was filed. Run the tests to see current failure mode. |
| 3 | Fix Tier A OrderService tests (TRUNK-4772) | These were disabled after removal of deprecated methods. Determine if the tests need to be rewritten against current API or deleted. |
| 4 | Fix Tier B PersonNameValidator tests (RA-543) | 8 tests for leading/trailing space validation. Check if `PersonNameValidator` now handles whitespace trimming and update tests accordingly. |
| 5 | Fix Tier B tests without tickets | For each, run the test to determine current failure mode and fix or delete as appropriate. |
| 6 | Re-classify Tier C | Move utility classes out of test directories or add documentation explaining why they are disabled. For `PatientDAOTest` manual-run test, consider converting to an integration test profile. |
| 7 | Add `@Disabled` reason strings | For any tests that must remain disabled, ensure every `@Disabled` annotation includes a reason string explaining why, e.g., `@Disabled("TRUNK-XXXX: <brief description>")`. |

### Dependencies / Blockers

- Ticket triage requires access to OpenMRS JIRA (https://issues.openmrs.org)
- Some fixes may require changes to production code if the underlying bugs still exist
- SchedulerServiceTest (TRUNK-4212) and SerializedObjectDAOTest (TRUNK-4704) may have deep architectural dependencies

### Timeline Estimate

- **Ticket triage**: 1 day
- **Tier A fixes** (8 tests): 3-5 days
- **Tier B fixes** (20 tests): 5-8 days
- **Tier C cleanup**: 1 day
- **Total**: 10-15 days

### Success Metrics

- Reduce `@Disabled` count from 40+ to fewer than 10 (Tier C utilities only)
- All remaining `@Disabled` annotations include a reason string
- Re-enabled tests pass on CI

---

## Priority 3: Low Coverage in AOP-Handled Methods (Medium Impact, Medium Effort)

### Problem

Methods like `PersonServiceImpl.voidRelationship()` (lines 493-500) have low branch coverage because the `BaseVoidHandler` (invoked via AOP by `RequiredDataAdvice`) sets `voided=true` **before** the method body executes. By the time `voidRelationship()` runs, the object is already voided, so the method simply calls `saveRelationship()`.

This pattern affects all `void*` methods on `Voidable` entities across the service layer. The existing tests in `PersonServiceTest.java` (lines 1743-1781) document this at TRUNK-5151.

### AOP Execution Flow

```
1. Client calls personService.voidRelationship(relationship, reason)
2. RequiredDataAdvice (AOP) intercepts the call
3. BaseVoidHandler.handle() sets voided=true, voidReason, voidedBy, dateVoided
4. PersonServiceImpl.voidRelationship() executes (relationship already voided)
5. voidRelationship() just calls saveRelationship() since voided is already true
```

### Affected Methods (Pattern: `void*` on Voidable entities)

| Service | Method | Implementation File |
|---------|--------|-------------------|
| `PersonService` | `voidRelationship()` | `PersonServiceImpl.java:493-500` |
| `PersonService` | `voidPerson()` | `PersonServiceImpl.java:354-361` |
| `PersonService` | `voidPersonName()` | `PersonServiceImpl.java:713-716` |
| `PersonService` | `voidPersonAddress()` | `PersonServiceImpl.java:976-979` |
| All services | Any `void*` method on `Voidable` entities | Various `*ServiceImpl.java` |

### Action Items

| # | Task | Details |
|---|------|---------|
| 1 | Audit all `void*` methods | Identify every service method that follows the AOP-voiding pattern. Determine which have meaningful logic after AOP processing vs. which are pure pass-throughs. |
| 2 | Add unit tests that bypass AOP | For methods with meaningful post-AOP logic, write unit tests using mocked services (no Spring context) to test the method body directly, bypassing the AOP layer. |
| 3 | Add integration tests that verify end-to-end voiding | Ensure integration tests cover the full AOP + service method flow. The existing tests in `PersonServiceTest.java` already do this well. |
| 4 | Test `BaseVoidHandler` edge cases | Add tests for `BaseVoidHandler.handle()` covering: already-voided objects, null `voidedBy`, null `dateVoided`, re-voiding scenarios (line 59: `!voidableObject.getVoided() || voidableObject.getVoidedBy() == null`). |
| 5 | Document the AOP coverage pattern | Add a section to the developer guide explaining why `void*` methods have low branch coverage and how to properly test them. |
| 6 | Consider refactoring pass-through methods | For methods like `voidRelationship()` that only call `saveRelationship()`, evaluate whether the method body is necessary or if the AOP handler provides sufficient logic. If the method is a pure pass-through, the low coverage is acceptable and should be excluded from coverage targets. |

### Strategy for Testing AOP-Intercepted Code

**Approach A: Unit tests with mocks (recommended for method-body logic)**
```java
@Test
public void voidRelationship_shouldReturnNullForNullInput() {
    PersonServiceImpl service = new PersonServiceImpl();
    // Test the null-check branch directly without AOP
    assertNull(service.voidRelationship(null, "reason"));
}
```

**Approach B: Integration tests (recommended for end-to-end behavior)**
Already implemented in `PersonServiceTest.java`. These tests verify that after calling `voidRelationship()`, the entity is properly voided with all attributes set. Continue this pattern.

**Approach C: JaCoCo exclusions for pure pass-through methods**
If a `void*` method contains no meaningful logic beyond delegating to `save*`, configure JaCoCo to exclude it from coverage calculations to avoid misleading metrics:
```xml
<configuration>
    <excludes>
        <!-- Methods where AOP handles all logic -->
        <exclude>**/api/impl/*ServiceImpl.voidRelationship*</exclude>
    </excludes>
</configuration>
```
This approach should be used sparingly and only after confirming the method is a true pass-through.

### Dependencies / Blockers

- TRUNK-5151 should be reviewed for any upstream resolution
- Changes to `BaseVoidHandler` behavior could affect all void operations

### Timeline Estimate

- **Audit**: 2 days
- **Unit tests for method bodies**: 3-4 days
- **BaseVoidHandler edge case tests**: 2 days
- **Documentation**: 1 day
- **Total**: 8-10 days

### Success Metrics

- All `void*` methods with meaningful logic have direct unit tests
- `BaseVoidHandler` has >90% branch coverage
- Coverage delta for `PersonServiceImpl` increases by at least 5%
- AOP testing pattern is documented for future contributors

---

## Priority 4: General Coverage Infrastructure Improvements (Low Urgency, Ongoing)

### Current JaCoCo Configuration

```xml
<!-- pom.xml lines 854-870 -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.13</version>
    <configuration>
        <includes>
            <include>org/openmrs/**</include>
        </includes>
    </configuration>
    <executions>
        <execution>
            <id>prepare-agent</id>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

### Action Items

| # | Task | Details |
|---|------|---------|
| 1 | Add JaCoCo `report` goal | The current config only has `prepare-agent`. Add a `report` execution to generate HTML/XML reports during `mvn verify`. |
| 2 | Add JaCoCo `check` goal with minimum thresholds | Enforce minimum coverage thresholds per module to prevent coverage regression. Start with current baseline and incrementally increase. |
| 3 | Generate per-module coverage reports | Configure JaCoCo to produce separate reports for `api`, `web`, and `webapp` modules. |
| 4 | Add coverage badge to README | Use Coveralls or JaCoCo badges to make coverage visible. |
| 5 | Set up coverage diff reporting on PRs | Configure CI to report coverage changes on pull requests to catch regressions early. |

### Proposed JaCoCo Enhancement

```xml
<executions>
    <execution>
        <id>prepare-agent</id>
        <goals><goal>prepare-agent</goal></goals>
    </execution>
    <execution>
        <id>report</id>
        <phase>verify</phase>
        <goals><goal>report</goal></goals>
    </execution>
    <execution>
        <id>check</id>
        <phase>verify</phase>
        <goals><goal>check</goal></goals>
        <configuration>
            <rules>
                <rule>
                    <element>BUNDLE</element>
                    <limits>
                        <limit>
                            <counter>LINE</counter>
                            <value>COVEREDRATIO</value>
                            <minimum>0.50</minimum> <!-- Start conservative, increase over time -->
                        </limit>
                    </limits>
                </rule>
            </rules>
        </configuration>
    </execution>
</executions>
```

### Timeline Estimate

- **JaCoCo report/check goals**: 1 day
- **PR coverage reporting**: 2 days
- **Ongoing threshold increases**: Quarterly reviews

### Success Metrics

- Coverage reports generated on every build
- Coverage never drops below established baseline
- Coverage trending upward quarter-over-quarter

---

## Overall Timeline

| Phase | Tasks | Duration | Priority |
|-------|-------|----------|----------|
| Phase 1 (Week 1) | Assertion validation check | 2-3 days | P1 |
| Phase 2 (Weeks 1-2) | Disabled test triage + Tier A fixes | 4-6 days | P2 |
| Phase 3 (Weeks 2-4) | Disabled test Tier B fixes + AOP audit | 8-12 days | P2/P3 |
| Phase 4 (Week 4+) | AOP test improvements + Coverage infra | 5-8 days | P3/P4 |
| Ongoing | Coverage threshold increases | Quarterly | P4 |

**Total estimated effort**: 20-30 engineering days

## Overall Success Metrics

| Metric | Current State | Target |
|--------|--------------|--------|
| `@Disabled` test count | 40+ | < 10 |
| Tests without assertions | Unknown | 0 |
| `@Disabled` with reason strings | ~50% | 100% |
| `BaseVoidHandler` branch coverage | Unknown | > 90% |
| JaCoCo enforcement | None | Minimum thresholds on CI |
| Coverage trend | Unknown | Non-decreasing quarter-over-quarter |

## Appendix: Referenced JIRA Tickets

| Ticket | Summary | Referenced In |
|--------|---------|---------------|
| [TRUNK-5151](https://issues.openmrs.org/browse/TRUNK-5151) | AOP void handler coverage issue | `PersonServiceTest.java:1750-1753, 1770-1773` |
| [TRUNK-1956](https://issues.openmrs.org/browse/TRUNK-1956) | Encounter paging test failures | `EncounterServiceTest.java:1931` |
| [TRUNK-4772](https://issues.openmrs.org/browse/TRUNK-4772) | OrderService deprecated method removal | `OrderServiceTest.java:1624, 1678, 1777` |
| [TRUNK-3945](https://issues.openmrs.org/browse/TRUNK-3945) | HL7 service test failures | `HL7ServiceTest.java:193, 241` |
| [TRUNK-4212](https://issues.openmrs.org/browse/TRUNK-4212) | SchedulerService test failures | `SchedulerServiceTest.java:39` |
| [TRUNK-4704](https://issues.openmrs.org/browse/TRUNK-4704) | Serialization with Hibernate 4 | `SerializedObjectDAOTest.java:33` |
| [TRUNK-5153](https://issues.openmrs.org/browse/TRUNK-5153) | ProviderDAO exception mismatch | `ProviderEditorTest.java:37` |
| [TRUNK-6083](https://issues.openmrs.org/browse/TRUNK-6083) | UserService CI docker failure | `UserServiceTest.java:726` |
| [RA-543](https://issues.openmrs.org/browse/RA-543) | PersonName whitespace validation | `PersonNameValidatorTest.java:760-858` |
