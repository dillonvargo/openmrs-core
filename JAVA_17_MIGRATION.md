# Java 17 Migration Guide

## Overview

OpenMRS Core now requires Java 17 or higher. This change was necessary to support our upgraded dependencies:
- Spring Framework 6.2 (requires Java 17+)
- Hibernate ORM 6.6 (requires Java 11+, recommends Java 17+)
- Jakarta EE 11 (requires Java 17+)

## For Developers

### Installing Java 17

We recommend using Eclipse Temurin (formerly AdoptOpenJDK):

**macOS (using Homebrew):**
```bash
brew install --cask temurin17
```

**Ubuntu/Debian:**
```bash
wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo apt-key add -
echo "deb https://packages.adoptium.net/artifactory/deb $(awk -F= '/^VERSION_CODENAME/{print$2}' /etc/os-release) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt update
sudo apt install temurin-17-jdk
```

**Windows:**
Download and install from https://adoptium.net/temurin/releases/?version=17

### Verifying Your Installation

```bash
java -version
```

You should see output like:
```
openjdk version "17.0.x" 2024-xx-xx
OpenJDK Runtime Environment Temurin-17.0.x+x (build 17.0.x+x)
OpenJDK 64-Bit Server VM Temurin-17.0.x+x (build 17.0.x+x, mixed mode, sharing)
```

### Building OpenMRS Core

```bash
mvn clean install
```

If you're using an older Java version, you'll see an error:
```
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-enforcer-plugin:3.6.1:enforce
[ERROR] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion failed with message:
[ERROR] OpenMRS Core requires Java 17 or higher to build and run.
```

## For Module Developers

### Module Compatibility

If you maintain an OpenMRS module, you should:

1. **Update your module's minimum Java version** to Java 17 in your `pom.xml`
2. **Test your module** with OpenMRS Core running on Java 17
3. **Update your CI/CD** to test with Java 17

### Module pom.xml Updates

```xml
<properties>
    <maven.compiler.release>17</maven.compiler.release>
</properties>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.14.0</version>
            <configuration>
                <release>${maven.compiler.release}</release>
            </configuration>
        </plugin>
    </plugins>
</build>
```

## For Implementers

### System Requirements

Ensure your deployment environment has Java 17 or higher installed:

**Check your current Java version:**
```bash
java -version
```

**Update your application server:**
- Tomcat: Use Tomcat 10.1+ or Tomcat 11+ (both support Java 17)
- Jetty: Use Jetty 11+ (supports Java 17)

### Docker Deployments

If you're using the official OpenMRS Docker images, no action is needed - they already include Java 21.

### Manual Deployments

1. Install Java 17 on your server
2. Update your application server to a version that supports Java 17
3. Deploy the updated OpenMRS WAR file
4. Restart your application server

## Known Issues and Compatibility

### Locale Formatting Changes

Java 17 changed the formatting of locale variants. This has been addressed in the codebase, but if you have custom code that relies on `Locale.getDisplayVariant()`, you may need to update it.

**Example:**
```java
// Java 8-16
locale.getDisplayVariant() // Returns: "Traditional_WIN"

// Java 17+
locale.getDisplayVariant() // Returns: "Traditional, WIN"
```

### Reflection and Encapsulation

Java 17 has stronger encapsulation of JDK internals. If your code uses reflection to access internal JDK classes, you may need to:
- Use public APIs instead
- Add JVM flags like `--add-opens` (not recommended for production)

## Benefits of Java 17

### Performance Improvements
- Better garbage collection (ZGC, Shenandoah)
- Improved JIT compilation
- Reduced memory footprint

### Language Features
- Sealed classes (Java 17)
- Pattern matching for switch (preview in Java 17)
- Records (Java 16)
- Text blocks (Java 15)

### Security
- Enhanced security algorithms
- Improved TLS support
- Regular security updates until September 2029

## Support

If you encounter issues with the Java 17 upgrade:
1. Check the [OpenMRS Talk forum](https://talk.openmrs.org)
2. File an issue at https://issues.openmrs.org
3. Ask in the #dev channel on [OpenMRS Slack](https://slack.openmrs.org)

## FAQ

**Q: Why Java 17 instead of Java 11?**
A: Spring Framework 6.2 requires Java 17 as a baseline. Since Spring is a core dependency, we must use Java 17.

**Q: Can I still run OpenMRS on Java 8?**
A: No. Starting with this release, Java 17 is the minimum requirement. You must upgrade your Java installation.

**Q: Will my existing modules work with Java 17?**
A: Most modules should work without changes. However, module developers should test their modules with Java 17 and update if necessary.

**Q: What about Java 21?**
A: Java 21 is fully supported. The project builds with Java 21 and runs on Java 21. However, Java 17 is the minimum requirement.

**Q: How long will Java 17 be supported?**
A: Java 17 is an LTS release with support until September 2029, giving us 5+ years of support.

**Q: What if I encounter issues with Java 17?**
A: Please report issues on the OpenMRS JIRA (https://issues.openmrs.org) or ask for help on OpenMRS Talk (https://talk.openmrs.org).

**Q: Do I need to change my module's code?**
A: Most modules will work without changes. However, you should:
1. Update your pom.xml to require Java 17
2. Test your module with Java 17
3. Update any code that uses deprecated APIs

**Q: What about performance?**
A: Java 17 generally offers better performance than Java 8 due to improvements in garbage collection, JIT compilation, and other optimizations.
