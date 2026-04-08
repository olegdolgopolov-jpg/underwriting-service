buildscript {
    dependencies {
        classpath("com.google.cloud.tools:jib-spring-boot-extension-gradle:0.1.0")
    }
}

plugins {
    id("org.springframework.boot")
    id("com.google.cloud.tools.jib")
    application
}

group = "com.huspy.template.application"

application {
    mainClass.set("com.huspy.template.ApplicationKt")
}

springBoot {
    buildInfo()
}

val jibExtensionVersion = project.properties["jibExtensionVersion"]

dependencies {
    implementation(project(":core"))
    implementation(project(":web"))
    implementation(project(":infra"))
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    implementation("org.springframework.cloud:spring-cloud-starter")

    // Metrics
    implementation("io.micrometer:micrometer-core")
    implementation("io.micrometer:micrometer-registry-datadog")
    implementation("org.hibernate.orm:hibernate-micrometer")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
}

tasks {
    jib {
        to {
            image = "gcr.io/myapp/jib-image"
        }
        pluginExtensions {
            pluginExtension {
                implementation = "com.google.cloud.tools.jib.gradle.extension.springboot.JibSpringBootExtension"
            }
        }
    }
}
