plugins {
    kotlin("plugin.spring")
    id("java-test-fixtures")
}

group = "com.huspy.template.core"

val fakerVersion = project.properties["fakerVersion"]

dependencies {
    api("org.springframework:spring-beans")
    api("org.springframework:spring-context")
    api("org.springframework.data:spring-data-commons")
    api("org.springframework.retry:spring-retry")
    api("org.springframework:spring-tx")

    testFixturesApi("net.datafaker:datafaker:$fakerVersion")
}
