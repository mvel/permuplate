import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.2.0"
}

group = "org.mvel.permuplate"
version = "1.0.0-alpha1"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    // Algorithm library — bundled into plugin zip.
    // Requires: /opt/homebrew/bin/mvn -pl permuplate-ide-support package -am
    // Run from permuplate root before building this module.
    implementation(files("../permuplate-ide-support/target/permuplate-ide-support-1.0.0-alpha1.jar"))

    // JavaParser — used by PermuteAnnotationValueInspection and PermuteThrowsTypeInspection
    // to validate annotation/type syntax after stubbing JEXL expressions.
    implementation("com.github.javaparser:javaparser-core:3.25.9")

    // Apache Commons JEXL3 — used by JexlAnnotator for expression syntax validation
    // (validation pattern adapted from jenkinsci/idea-stapler-plugin, BSD-2-Clause)
    implementation("org.apache.commons:commons-jexl3:3.3")

    intellijPlatform {
        intellijIdeaCommunity("2023.2")
        bundledPlugin("com.intellij.java")   // Java PSI APIs
        instrumentationTools()               // @NotNull/@Nullable parameter instrumentation
        testFramework(TestFrameworkType.Platform)
        testFramework(TestFrameworkType.JUnit5)
    }

    // JUnit 4 — required by BasePlatformTestCase (IntelliJ's JUnit3-style test base)
    testImplementation("junit:junit:4.13.2")

    // Annotation types available in test fixtures
    testImplementation(files(
        "../permuplate-annotations/target/permuplate-annotations-1.0.0-alpha1.jar"
    ))
}

intellijPlatform {
    pluginConfiguration {
        id = "org.mvel.permuplate"
        name = "Permuplate"
        version = "1.0.0-alpha1"
        description = "IDE support for Permuplate annotation-driven code generation"
        ideaVersion {
            sinceBuild = "232"       // 2023.2 minimum
            untilBuild = provider { null }  // no upper bound — works on all future builds
        }
    }
}
