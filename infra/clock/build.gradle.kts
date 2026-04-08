group = "com.huspy.template.infra.clock"

plugins {
    kotlin("plugin.spring")
}

dependencies {
    implementation("com.huspy.commons:huspy-commons:${project.properties["huspyCommonsVersion"]}")
    implementation(project(":core"))

    implementation("org.springframework:spring-beans")
    implementation("org.springframework:spring-context")
}
