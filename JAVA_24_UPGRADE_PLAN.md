# OpenMRS Core: Java 24 Upgrade Plan

## Executive Summary

This document outlines a step-by-step plan to upgrade OpenMRS Core from its current Java 21 primary target to Java 24. The codebase (version 3.0.0-SNAPSHOT) has already migrated most Jakarta EE dependencies but retains several legacy `javax.*` dependencies, outdated libraries, and dead code from the pre-Java 9 era that must be addressed.

---

## Current State

| Area | Current Value |
|------|--------------|
| `javaCompilerVersion` (pom.xml:1311) | 21 |
| `test-module` compiler version (test-module/pom.xml:45) | 1.8 |
| Dockerfile dev JDK (Dockerfile:11) | `eclipse-temurin-21` |
| Dockerfile runtime JDK (Dockerfile:12) | `jdk21-temurin` |
| CI matrix (build.yaml:24) | Java 21 only (24 commented out) |
| README minimum Java version (README.md:47) | Java 8 |
| Spring Framework version (pom.xml:1325) | 6.2.11 |
| Hibernate version (pom.xml:1326) | 6.6.23.Final |

---

## Phase 1: Remove Dead Code and Legacy References (Non-Breaking)

These changes have zero runtime impact and can be merged independently.

### 1.1 Remove `tools.jar` / `classes.jar` Profiles

**File:** `tools/pom.xml` (lines 25-62)

**What:** Two Maven profiles (`default-tools.jar` and `mac-tools.jar`) reference `${java.home}/../lib/tools.jar` and `${java.home}/../Classes/classes.jar` respectively. These JARs were part of the JDK internal structure and were removed in Java 9 (JEP 220). On any JDK 9+, the file-existence activation conditions will never be true, making these profiles dead code.

**Action:** Delete both `<profile>` blocks entirely from `tools/pom.xml`. Also remove the corresponding exclusion reference in the Dockerfile (line 50):
```
#RUN mvn $MVN_SETTINGS -B dependency:go-offline -P !default-tools.jar,!mac-tools.jar ...
```

**Risk:** None. The profiles never activate on JDK 9+.

**Dependencies:** None.

### 1.2 Consolidate Redundant Mockito/ByteBuddy Java Version Profiles

**File:** `pom.xml` (lines 1171-1252)

**What:** Three profiles (`java17`, `java21`, `java24`) all specify identical dependency overrides:
- `mockito-core` 5.19.0
- `byte-buddy` 1.17.7
- `byte-buddy-agent` 1.17.7

The base `mockitoVersion` property (line 1335) is already set to 5.19.0. These profiles were originally created to work around a NullPointerException in mockito-core 3.12.4 on Java 17, but that issue is fully resolved by the current Mockito 5.19.0 version declared in the base properties.

**Action:** Delete all three profile blocks (`java17`, `java21`, `java24`). The base `<dependencyManagement>` section already declares the correct versions. If byte-buddy versions need explicit pinning, add them once in the base `<dependencyManagement>` section rather than duplicating across profiles.

**Risk:** Low. Verify that `mvn dependency:tree` resolves the same Mockito and ByteBuddy versions after removal.

**Dependencies:** None.

### 1.3 Remove Legacy Travis CI Configuration

**File:** `.travis.yml`

**What:** Configures builds for openjdk8 through openjdk15 on Ubuntu Trusty. This is completely outdated -- the project now uses GitHub Actions (`.github/workflows/build.yaml`) and targets Java 21+.

**Action:** Delete `.travis.yml` entirely.

**Risk:** None. Travis CI is no longer used.

**Dependencies:** None.

---

## Phase 2: Dependency Migrations (Breaking -- Requires Code Changes)

These changes require updating both POM files and Java source code. They should be done together or in quick succession on a feature branch.

### 2.1 Migrate `javax.mail` to `jakarta.mail`

**Scope:** This is the most impactful migration as it requires source code changes.

#### POM Changes

| File | Line(s) | Old | New |
|------|---------|-----|-----|
| `pom.xml` | 386-396 | `javax.mail:javax.mail-api:1.6.2` | `jakarta.mail:jakarta.mail-api:2.1.3` |
| `pom.xml` | 578-589 | `com.sun.mail:javax.mail:1.6.2` (runtime) | `org.eclipse.angus:angus-mail:2.0.3` (runtime) |
| `api/pom.xml` | 180-181 | `javax.mail:javax.mail-api` | `jakarta.mail:jakarta.mail-api` |
| `api/pom.xml` | 283-284 | `com.sun.mail:javax.mail` | `org.eclipse.angus:angus-mail` |

#### Java Source Code Changes

The following files contain `javax.mail.*` imports that must be changed to `jakarta.mail.*`:

1. **`api/src/main/java/org/openmrs/notification/mail/MailMessageSender.java`** (lines 12-17)
   - `javax.mail.Session` -> `jakarta.mail.Session`
   - `javax.mail.Transport` -> `jakarta.mail.Transport`
   - `javax.mail.internet.InternetAddress` -> `jakarta.mail.internet.InternetAddress`
   - `javax.mail.internet.MimeBodyPart` -> `jakarta.mail.internet.MimeBodyPart`
   - `javax.mail.internet.MimeMessage` -> `jakarta.mail.internet.MimeMessage`
   - `javax.mail.internet.MimeMultipart` -> `jakarta.mail.internet.MimeMultipart`
   - Also line 113: `javax.mail.Message.RecipientType.TO` -> `jakarta.mail.Message.RecipientType.TO`

2. **`api/src/main/java/org/openmrs/api/context/Context.java`** (lines 77-79)
   - `javax.mail.Authenticator` -> `jakarta.mail.Authenticator`
   - `javax.mail.PasswordAuthentication` -> `jakarta.mail.PasswordAuthentication`
   - `javax.mail.Session` -> `jakarta.mail.Session`

**Risk:** Medium. All code that creates or consumes `javax.mail` types will break at compile time if not updated. Any OpenMRS modules that depend on these classes and reference `javax.mail` types will also need updating.

**Dependencies:** None (this is independent of other migrations).

**Note on `javax.xml.*`, `javax.crypto.*`, `javax.imageio.*` imports:** These packages are part of the JDK itself (modules `java.xml`, `java.security.jgss`/`java.base`, `java.desktop`) and do NOT need migration to Jakarta. They remain as `javax.*` in all Java versions including Java 24.

### 2.2 Migrate `javax.servlet-api` in test-module

#### POM Changes

| File | Line(s) | Old | New |
|------|---------|-----|-----|
| `test-module/pom.xml` | 98-103 | `javax.servlet:javax.servlet-api:4.0.1` | `jakarta.servlet:jakarta.servlet-api:6.1.0` |
| `test-module/pom.xml` | 67-68 | Exclusion of `javax.servlet:servlet-api` | Update exclusion to `jakarta.servlet:jakarta.servlet-api` or remove if no longer needed |
| `test-module/omod/pom.xml` | 83-87 | `javax.servlet:javax.servlet-api` | `jakarta.servlet:jakarta.servlet-api` |

**Also update:** `test-module/pom.xml` line 45: change `<javaCompilerVersion>1.8</javaCompilerVersion>` to `<javaCompilerVersion>21</javaCompilerVersion>` (or remove to inherit from parent). Java 8 source/target is incompatible with a Java 24 build and the main project already targets 21.

**Risk:** Low-Medium. The main project already uses `jakarta.servlet-api:6.1.0` (pom.xml:100-103). This aligns the test-module with the rest of the project.

**Dependencies:** None.

---

## Phase 3: Outdated Library Upgrades (Potentially Breaking)

These upgrades address libraries that are EOL or have known Java 17+ compatibility issues. Each should be done as a separate commit/PR to isolate failures.

### 3.1 Upgrade Apache Velocity 1.7 to Velocity Engine 2.x

**File:** `pom.xml` (lines 136-160)

**What:** Apache Velocity 1.7 was released in 2010 and has known issues with newer Java versions (reflection access, removed SecurityManager in Java 17+). The successor project is `org.apache.velocity:velocity-engine-core`.

**Action:**
1. Replace:
   ```xml
   <groupId>org.apache.velocity</groupId>
   <artifactId>velocity</artifactId>
   <version>1.7</version>
   ```
   with:
   ```xml
   <groupId>org.apache.velocity</groupId>
   <artifactId>velocity-engine-core</artifactId>
   <version>2.4.1</version>
   ```
2. Replace `velocity-tools:2.0.1-atlassian-2` with the Velocity Tools 3.x equivalent or remove if unused.
3. Update Java source files that use Velocity API. Key files using Velocity:
   - `web/src/main/java/org/openmrs/web/filter/StartupFilter.java`
   - `web/src/main/java/org/openmrs/web/filter/initialization/InitializationFilter.java`
   - `web/src/main/java/org/openmrs/web/filter/update/UpdateFilter.java`
   - `web/src/main/java/org/openmrs/web/filter/startuperror/StartupErrorFilter.java`
   - `web/src/main/java/org/openmrs/web/filter/util/LocalizationTool.java`
   - `api/src/main/java/org/openmrs/notification/mail/velocity/VelocityMessagePreparator.java`
   - `api/src/main/java/org/openmrs/util/VelocityExceptionHandler.java`
   - `api/src/main/java/org/openmrs/api/context/Context.java`

**Breaking API changes in Velocity 2.x:**
- `org.apache.velocity.app.Velocity` initialization API has changed
- `org.apache.velocity.runtime.RuntimeConstants` constant names have changed
- Logging integration is now SLF4J-based (already used by OpenMRS)
- `velocity-tools` 2.x is replaced by `velocity-tools` 3.x with a different package structure

**Risk:** High. Velocity is deeply integrated into the web filter layer (initialization wizard, update filter, startup error pages). Thorough testing of the setup wizard and update flows is required.

**Dependencies:** None, but should be done before Phase 4 to avoid compounding changes.

### 3.2 Upgrade Groovy 2.4.21 to Groovy 4.x

**File:** `pom.xml` (lines 291-294)

**What:** Groovy 2.4.x reached EOL in 2020. It uses internal JDK APIs that are increasingly restricted in Java 17+ and fully blocked in Java 24. The current dependency is:
```xml
<groupId>org.codehaus.groovy</groupId>
<artifactId>groovy-all</artifactId>
<version>2.4.21</version>
```

**Action:** Upgrade to Groovy 4.x (Apache Groovy):
```xml
<groupId>org.apache.groovy</groupId>
<artifactId>groovy-all</artifactId>
<version>4.0.24</version>
<type>pom</type>
```
Note the group ID changed from `org.codehaus.groovy` to `org.apache.groovy` in Groovy 4.x.

Also update `api/pom.xml` (line 243-244) which references this dependency.

**Risk:** Medium. No direct Groovy imports were found in Java source code, suggesting Groovy is used as a scripting engine at runtime (for user-defined scripts/rules). Groovy 4.x is largely backward-compatible with Groovy scripts, but some edge cases in dynamic typing and metaprogramming may break. Test any user-facing scripting functionality.

**Dependencies:** None.

### 3.3 Consider Upgrading Other Aging Dependencies

The following are not strictly required for Java 24 compatibility but should be evaluated:

| Dependency | Current | Notes |
|-----------|---------|-------|
| `org.codehaus.jackson:jackson-core-asl:1.9.14-MULE-002` | Legacy Jackson 1.x | Project already uses `com.fasterxml.jackson` 2.19.2. Remove the old Jackson 1.x if possible. |
| `commons-collections:commons-collections:3.2.2` | Legacy 3.x | Project also has `commons-collections4:4.4`. Migrate consumers to 4.x if feasible. |
| `com.sun.activation:jakarta.activation:2.0.1` | Old Sun/Oracle reference impl | Consider replacing with `org.eclipse.angus:angus-activation:2.0.2` |
| `mysql:mysql-connector-java:8.0.30` | Renamed | Oracle renamed this to `com.mysql:mysql-connector-j`. The old artifact is a redirect but should be updated. |

**Risk:** Low-Medium per change. These are improvements but not blockers for Java 24.

---

## Phase 4: Build and Runtime Configuration (Non-Breaking)

### 4.1 Update `javaCompilerVersion` to 24

**File:** `pom.xml` (line 1311)

**Action:** Change `<javaCompilerVersion>21</javaCompilerVersion>` to `<javaCompilerVersion>24</javaCompilerVersion>`.

This controls `maven-compiler-plugin` source/target (lines 641-642) and the formatter plugin (lines 703-705).

**Risk:** Low once all dependency upgrades are complete. Java 24 is backward-compatible at the language level with Java 21.

**Dependencies:** Must be done AFTER Phases 2 and 3, since Java 24 source level compilation may surface issues with deprecated/removed APIs in old library versions.

### 4.2 Update Docker Configuration

**File:** `Dockerfile` (lines 11-12)

**Action:**
```dockerfile
# Before
ARG DEV_JDK=eclipse-temurin-21
ARG RUNTIME_JDK=jdk21-temurin

# After
ARG DEV_JDK=eclipse-temurin-24
ARG RUNTIME_JDK=jdk24-temurin
```

**Pre-requisite:** Verify that the `eclipse-temurin-24` Maven image and `jdk24-temurin` Tomcat image exist on Docker Hub. As of this writing, Java 24 GA images may not yet be available -- if not, this step should be deferred until Temurin publishes Java 24 GA images.

**Risk:** Low, assuming Docker images are available. Test the full Docker build pipeline (`docker compose build && docker compose up`).

**Dependencies:** Phase 4.1 (compiler version) should be done first.

### 4.3 Update CI Workflow

**File:** `.github/workflows/build.yaml` (lines 23-31)

**Action:** Uncomment Java 24 in the matrix and optionally remove Java 21 (or keep both during transition):

```yaml
java-version:
  - 21
  - 24
```

Also uncomment the Windows + Java 24 exclusion/inclusion as needed. Remove the comment on line 25-26:
```
#  Current spring version only supports up to java 21
#  - 24
```

**Note:** The comment states Spring doesn't support Java 24. Spring Framework 6.2.x does support Java 21 as its baseline and has been tested up to Java 23/24 in recent releases. Verify with Spring's compatibility matrix before enabling.

**Risk:** Low. CI failures will be caught before merging.

**Dependencies:** All of Phases 1-3 and 4.1-4.2 should be done first.

### 4.4 Update JVM Arguments

**File:** `pom.xml` (line 1350)

**What:** The current argLine includes `-Djava.locale.providers=COMPAT`. The `COMPAT` locale provider was deprecated in Java 21 and may be removed in future versions. Verify that tests pass without it or switch to `CLDR` (the default since Java 9).

**Action:** Test removing `-Djava.locale.providers=COMPAT` or replacing with `-Djava.locale.providers=CLDR,COMPAT` as a transitional step.

**Risk:** Low-Medium. Locale-sensitive tests may produce different results with CLDR data. Run the full test suite to verify.

---

## Phase 5: Documentation Updates (Non-Breaking)

### 5.1 Update README.md

**File:** `README.md` (line 47)

**Action:** Change:
```
If you want to build the master branch you will need a Java JDK of minimum version 8.
```
to:
```
If you want to build the master branch you will need a Java JDK of minimum version 24.
```

Also update the Prerequisites section to mention Java 24 specifically and remove references to older versions.

### 5.2 Update CI Comments and Build File References

- Remove the "Current spring version only supports up to java 21" comment in `build.yaml`
- Update any remaining references to Java 21 as the minimum in code comments

---

## Recommended Execution Order

```
Phase 1 (parallel, independent PRs)
  |-- 1.1 Remove tools.jar profiles
  |-- 1.2 Consolidate Mockito profiles
  |-- 1.3 Remove .travis.yml
  |
  v
Phase 2 (sequential, one feature branch)
  |-- 2.1 javax.mail -> jakarta.mail (code + POM)
  |-- 2.2 javax.servlet in test-module (POM only)
  |
  v
Phase 3 (sequential, separate PRs)
  |-- 3.1 Velocity 1.7 -> 2.x
  |-- 3.2 Groovy 2.4 -> 4.x
  |-- 3.3 Other dependency updates (optional)
  |
  v
Phase 4 (sequential, one PR)
  |-- 4.1 javaCompilerVersion -> 24
  |-- 4.2 Docker JDK -> 24
  |-- 4.3 CI matrix -> include 24
  |-- 4.4 JVM arguments review
  |
  v
Phase 5 (single PR)
  |-- 5.1 README update
  |-- 5.2 Comment cleanup
```

## Transition Period Strategy

During the upgrade, the codebase may need to support both Java 21 and Java 24:

1. **Keep Java 21 in the CI matrix** alongside Java 24 until all phases are complete and stable.
2. **Use `--release 21`** in the Maven compiler plugin instead of separate source/target if you want to ensure backward compatibility during transition. Switch to `--release 24` only when ready to drop Java 21.
3. **Maintain the Docker images for both versions** by using build args: users can override `DEV_JDK` and `RUNTIME_JDK` at build time.
4. **Module compatibility:** Communicate the Java 24 requirement to module developers early. Modules using `javax.mail` or `javax.servlet` APIs will need updates.

## Risk Summary

| Change | Risk Level | Reversibility |
|--------|-----------|---------------|
| Remove tools.jar profiles | None | Easy (git revert) |
| Consolidate Mockito profiles | Low | Easy (git revert) |
| Remove .travis.yml | None | Easy (git revert) |
| javax.mail -> jakarta.mail | Medium | Medium (requires coordinated revert of POM + source) |
| javax.servlet in test-module | Low | Easy (POM-only revert) |
| Velocity 1.7 -> 2.x | High | Medium (API changes in source code) |
| Groovy 2.4 -> 4.x | Medium | Easy (POM-only if no source changes) |
| javaCompilerVersion -> 24 | Low | Easy (single property change) |
| Docker JDK -> 24 | Low | Easy (single line change) |
| CI matrix update | Low | Easy |
