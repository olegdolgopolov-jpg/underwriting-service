group = "com.huspy.template.infra.eventbus"

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

dependencies {

    implementation(projects.core)
    implementation(libs.avro)
    implementation(libs.huspyEventbusCore)
    implementation(libs.huspyEventbusKafka) {
        exclude(group = "io.swagger.core.v3", module = "swagger-annotations")
    }
    implementation(libs.huspyEventbusSpring) {
        exclude(group = "io.swagger.core.v3", module = "swagger-annotations")
    }
    implementation(libs.huspyAvroModels)

    testImplementation(testFixtures(projects.core))

    testFixturesImplementation(testFixtures(projects.core))
    testFixturesImplementation(libs.huspyEventbusCore)
    testFixturesImplementation(libs.huspyEventbusSpring)
    testFixturesImplementation(libs.kafkaSchemaRegistryClient)
    testFixturesImplementation(libs.springBootTest)
    testFixturesImplementation(libs.testContainerJunitJupiter)
    testFixturesImplementation(libs.testContainerKafka)
    testFixturesImplementation(libs.springBootTestContainers)
}
