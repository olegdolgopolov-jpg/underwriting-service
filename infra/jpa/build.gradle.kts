group = "com.huspy.template.infra.jpa"

plugins {
    alias(libs.plugins.kotlinJpa)
}

noArg {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.Embeddable")
    annotation("jakarta.persistence.MappedSuperclass")
}

dependencies {
    api(libs.springBootStarterDataJpa)
    api(libs.flywayCore)
    api(libs.postgresql)
    api(libs.flywayDatabasePostgresql)

    implementation(projects.core)

    testImplementation(libs.testcontainers)
    testImplementation(testFixtures(projects.core))

    testFixturesImplementation(libs.springBootTest)
    testFixturesImplementation(libs.testcontainers)
    testFixturesImplementation(libs.testcontainersPostgresql)
    testFixturesImplementation(libs.springBootTestContainers)
}
