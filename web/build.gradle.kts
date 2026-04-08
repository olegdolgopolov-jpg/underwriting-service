group = "com.huspy.template.web"

plugins {
    kotlin("plugin.spring")
    id("org.openapi.generator") version "7.12.0"
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

val testContainerVersion = project.properties["testContainersVersion"] as String
val springDocVersion = project.properties["springDocVersion"] as String

dependencies {
    implementation(project(":core"))
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springDocVersion")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web") {
        exclude(module = "spring-boot-starter-tomcat")
    }
    implementation("org.springframework.boot:spring-boot-starter-jetty")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("javax.validation:validation-api:2.0.1.Final")

    testImplementation("org.testcontainers:testcontainers:$testContainerVersion")
    testImplementation("org.testcontainers:postgresql:$testContainerVersion")
    testImplementation("org.testcontainers:junit-jupiter:$testContainerVersion")
    testImplementation("org.testcontainers:kafka:$testContainerVersion")
    testImplementation("io.mockk:mockk:1.13.2")
    testImplementation("com.ninja-squad:springmockk:4.0.2")

    testImplementation(testFixtures(project(":core")))
    testImplementation(project(":application"))
    testImplementation(project(":infra:jpa"))
}

// OpenApiGen

openApiGenerate {
    generatorName.set("kotlin-spring")
    inputSpec.set("$projectDir/src/main/resources/openapi/api.yaml")
    outputDir.set("$projectDir/build/generated")
    apiPackage.set("com.huspy.agents.api")
    modelPackage.set("com.huspy.agents.model")
    configOptions.put("dateLibrary", "java8")
    configOptions.put("useSpringBoot3", "true")
    configOptions.put("interfaceOnly", "true")
    configOptions.put("useTags", "true")
    globalProperties.set(
        mapOf(
            "generateSupportingFiles" to "false",
            "skipOperationExample" to "true",
        ),
    )
}

ktlint {
    filter {
        // Normal excludes for 'generated' classes don't work in klint.
        // This is a workaround for the bug.
        exclude { element ->
            val path = element.file.path
            path.contains("/generated/")
        }
    }
}

tasks.named("runKtlintCheckOverMainSourceSet") {
    mustRunAfter("openApiGenerate")
}
tasks.named("compileKotlin") {
    dependsOn("openApiGenerate")
}

kotlin {
    sourceSets["main"].apply {
        kotlin.srcDirs("build/generated/src/main/kotlin", "src/main/kotlin")
    }
}
