group = "com.huspy.template.web"

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

dependencies {
    implementation(projects.core)
    implementation(libs.springdoc)
    implementation(libs.springBootStarterValidation)
    implementation(libs.springBootStarterWeb) {
        exclude(module = "spring-boot-starter-tomcat")
    }
    implementation(libs.springBootStarterJetty)

    testImplementation(projects.application)

    testImplementation(libs.springBootStarterWebMvcTest)
    testImplementation(testFixtures(projects.core))
    testImplementation(testFixtures(projects.infra.jpa))

    testFixturesImplementation(testFixtures(projects.core))
}
