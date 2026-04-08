import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension
import org.gradle.jvm.tasks.Jar
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    `kotlin-dsl`
    kotlin("jvm")

    id("org.jlleitschuh.gradle.ktlint")

    // Spring Boot plugin configuration
    id("org.springframework.boot") apply false

    // Kotlin plugin for Spring
    kotlin("plugin.spring")
    kotlin("plugin.serialization")
    kotlin("plugin.noarg")

    id("jacoco")
    id("java-test-fixtures")
}

tasks.withType<Jar> {
    enabled = false
}

subprojects {
    apply(plugin = "kotlin")
    apply(plugin = "jacoco")
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "io.spring.dependency-management")
    apply(plugin = "java-test-fixtures")
    apply(plugin = "org.jetbrains.kotlin.plugin.spring")

    kotlin {
        jvmToolchain(21)
    }

    project.extensions.configure<DependencyManagementExtension>("dependencyManagement") {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:${project.properties["springBootVersion"]}")
            mavenBom("org.springframework.cloud:spring-cloud-dependencies:${project.properties["springCloudVersion"]}")
        }
    }

    ktlint {
        version.set(project.properties["ktlintVersion"] as String)
        // https://github.com/jenkinsci/warnings-ng-plugin/blob/main/SUPPORTED-FORMATS.md
        reporters {
            reporter(ReporterType.PLAIN)
            reporter(ReporterType.CHECKSTYLE)
        }
    }

    dependencies {
        implementation("org.springframework.boot:spring-boot-starter-logging")
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")
        implementation("org.jetbrains.kotlinx:kotlinx-serialization-json")
        implementation("com.huspy.commons:huspy-commons:${project.properties["huspyCommonsVersion"]}")
        runtimeOnly("net.logstash.logback:logstash-logback-encoder:${project.properties["logstashVersion"]}")
        testImplementation("org.springframework.boot:spring-boot-starter-test") {
            exclude(module = "mockito-core")
        }
        testImplementation("io.mockk:mockk:${project.properties["mockkVersion"]}")
        testImplementation("com.ninja-squad:springmockk:${project.properties["springMockkVersion"]}")
    }

    tasks.test {
        useJUnitPlatform()
        maxParallelForks = maxOf(Runtime.getRuntime().availableProcessors() / 2, 1)
        minHeapSize = "512m"
        maxHeapSize = "1024m"

        testLogging {
            events("passed", "skipped", "failed")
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
    version.set(project.properties["ktlintVersion"] as String)
    // https://github.com/jenkinsci/warnings-ng-plugin/blob/main/SUPPORTED-FORMATS.md
    reporters {
        reporter(ReporterType.PLAIN)
        reporter(ReporterType.CHECKSTYLE)
    }
}
