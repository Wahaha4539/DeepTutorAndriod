pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DeepTutorAndroid"
include(":app")
include(":core:model")
include(":core:storage")
include(":core:network")
include(":feature:conversation")
include(":feature:knowledge")
include(":feature:learning")
include(":feature:notes")
include(":feature:persona")
