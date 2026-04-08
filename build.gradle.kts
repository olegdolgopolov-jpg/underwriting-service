import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    `kotlin-dsl`
    alias(libs.plugins.kotlinJvm)

    alias(libs.plugins.ktlint)

    // Spring Boot plugin configuration
    alias(libs.plugins.springBoot) apply false

    // Kotlin plugin for Spring
    alias(libs.plugins.kotlinSpring)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.kotlinNoarg)

    alias(libs.plugins.jacoco)
    alias(libs.plugins.testFixtures)

    alias(libs.plugins.dependencyAnalysis)
}

tasks.withType<Jar> {
    enabled = false
}

subprojects {

    listOf(
        rootProject.libs.plugins.kotlinJvm,
        rootProject.libs.plugins.jacoco,
        rootProject.libs.plugins.ktlint,
        rootProject.libs.plugins.testFixtures,
        rootProject.libs.plugins.kotlinSpring,
        rootProject.libs.plugins.dependencyAnalysis,
    ).forEach { plugin ->
        apply(plugin = plugin.get().pluginId)
    }

    kotlin {
        jvmToolchain(21)
    }

    ktlint {
        debug.set(true)
        verbose.set(true)
        // https://github.com/jenkinsci/warnings-ng-plugin/blob/main/SUPPORTED-FORMATS.md
        reporters {
            reporter(ReporterType.PLAIN)
            reporter(ReporterType.CHECKSTYLE)
        }
    }

    dependencies {
        implementation(platform(rootProject.libs.springBootBom))
        implementation(platform(rootProject.libs.springCloudBom))
        runtimeOnly(rootProject.libs.logstashEncoder)
        testFixturesImplementation(platform(rootProject.libs.springBootBom))

        testImplementation(rootProject.libs.junitJupiter)
        testRuntimeOnly(rootProject.libs.junitPlatformLauncher)
    }

    extensions.configure<com.autonomousapps.DependencyAnalysisSubExtension>("dependencyAnalysis") {
        issues {
            onUnusedDependencies {
                severity("fail")
                // Ignore Spring Boot and Spring Cloud starters
                excludeRegex("org.springframework.boot:spring-boot-starter.*")
                excludeRegex("org.springframework.cloud:spring-cloud-starter.*")
            }
            onUsedTransitiveDependencies {
                severity("ignore")
            }
            onIncorrectConfiguration { severity("fail") }
            onRuntimeOnly {
                exclude(rootProject.libs.jacksonModuleKotlin)
            }
        }
    }

    tasks.test {
        useJUnitPlatform()
        minHeapSize = "512m"
        maxHeapSize = "2024m"

        testLogging {
            events("passed", "skipped", "failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showExceptions = true
            showCauses = true
            showStackTraces = true
        }

        finalizedBy(tasks.jacocoTestReport)
    }

    tasks.jacocoTestReport {
        dependsOn(tasks.test)
        reports {
            xml.required.set(true)
            html.required.set(true)
        }
    }

    tasks.jar {
        manifest {
            attributes(
                mapOf(
                    "Implementation-Title" to project.name,
                    "Implementation-Version" to project.version,
                ),
            )
        }
    }
}

// Verify inter-module dependencies
tasks.register("verifyLayerCommunication") {
    group = "verification"
    description = "Ensure no invalid dependencies between core, infra, web, and the application modules"

    doLast {
        val notAllowedDependencies =
            mapOf(
                Regex("^core$") to listOf("infra", "web", "application"),
                Regex("^infra.*$") to listOf("web", "application"),
                Regex("^web$") to listOf("application"),
                Regex("^application$") to listOf<String>(),
            )

        fun getDependencies(project: Project): Set<String> =
            project.configurations
                .findByName("implementation")
                ?.dependencies
                ?.map { it.name }
                ?.toSet()
                ?: emptySet()

        rootProject.allprojects.filter { it.path != ":" }.forEach { project ->
            val path = project.path.replaceFirst(":", "")

            notAllowedDependencies.entries.forEach { (regex, notAllowed) ->
                if (regex.matches(path)) {
                    getDependencies(project).forEach { dep ->
                        if (dep in notAllowed) {
                            throw GradleException("Project '$path' cannot depend on '$dep'.")
                        }
                    }
                }
            }
        }
    }
}

tasks.build {
    dependsOn("verifyLayerCommunication")
}

// Aggregate coverage report
tasks.register<JacocoReport>("aggregateJacocoReports") {
    dependsOn(subprojects.flatMap { it.tasks.withType<Test>() })

    val execFiles = subprojects.map { it.layout.buildDirectory.file("jacoco/test.exec") }
    executionData.setFrom(execFiles)

    val sourceDirs = files(subprojects.map { it.file("src/main/kotlin") })
    val classDirs = files(subprojects.map { it.file("build/classes/kotlin/main") })

    sourceDirectories.setFrom(sourceDirs)
    classDirectories.setFrom(classDirs)

    reports {
        xml.required.set(true)
        xml.outputLocation.set(file("$rootDir/application/build/reports/jacoco/jacocoRootReport.xml"))
    }
}

tasks.test {
    dependsOn("aggregateJacocoReports")
}

ktlint {
    version.set(rootProject.libs.versions.ktlint)
    filter {
        // Normal excludes for 'generated' classes don't work in ktlint.
        // This is a workaround for the bug.
        exclude("**/generated/**")
    }
}
