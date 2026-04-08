buildscript {
    dependencies {
        classpath("com.google.cloud.tools:jib-spring-boot-extension-gradle:0.1.0")
    }
}

plugins {
    alias(libs.plugins.springBoot)
    alias(libs.plugins.jib)
    application
}

group = "com.huspy.template.application"

application {
    mainClass.set("com.huspy.template.ApplicationKt")
}

springBoot {
    buildInfo()
}

dependencies {
    implementation(projects.core)
    implementation(projects.web)
    implementation(projects.infra)
    implementation(libs.springBootStarterActuator)
    implementation(libs.micrometerCore)
    implementation(libs.micrometerRegistryStatsd)
    implementation(libs.hibernateMicrometer)
    annotationProcessor(libs.springBootConfigurationProcessor)
    developmentOnly(libs.springBootDevtools)

    testImplementation(testFixtures(projects.core))
    testImplementation(testFixtures(projects.infra.jpa))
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
