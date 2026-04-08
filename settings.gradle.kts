rootProject.name = "template-service"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
    repositories {
        repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
        mavenCentral()
        google()
        maven {
            name = "Confluent"
            url = uri("https://packages.confluent.io/maven/")
        }
        listOf(
            "https://maven.pkg.github.com/huspy/commons" to "Commons",
            "https://maven.pkg.github.com/huspy/huspy-event-bus-sdks" to "EventBusSdk",
            "https://maven.pkg.github.com/huspy/huspy-events-catalogue" to "EventBusCatalogue",
        ).forEach { (url, name) ->
            maven {
                this.name = name
                this.url = uri(url)
                credentials {
                    username = System.getenv("GIT_USERNAME")
                    password = System.getenv("GIT_PASSWORD")
                }
            }
        }
    }
}

include(
    "application",
    "core",
    "web",
)

includeRecursive("infra")

fun includeRecursive(parent: String) =
    file(parent)
        .listFiles()
        ?.asSequence()
        ?.filter { it.isDirectory }
        ?.filter { !it.name.startsWith(".") }
        ?.filter { it.name != "build" }
        ?.filter { File(it, "build.gradle.kts").exists() }
        ?.map { it.name }
        ?.forEach { include("$parent:$it") }
