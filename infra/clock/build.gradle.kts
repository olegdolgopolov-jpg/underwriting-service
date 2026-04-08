group = "com.huspy.template.infra.clock"

plugins {
    kotlin("plugin.spring")
}

val commonsVersion = project.properties["commonsVersion"]

dependencies {
    implementation("com.huspy.commons:commons:$commonsVersion")
    implementation(project(":core"))

    implementation("org.springframework:spring-beans")
    implementation("org.springframework:spring-context")
}
