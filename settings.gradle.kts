pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        maven { url = uri("/home/hatch/workspace/tooling/local-maven-repo") }
        maven { url = uri("/home/hatch/workspace/shortdrama-kmp/local-repo") }
        google()
        mavenCentral()
    }
}
rootProject.name = "ShortDramaKMP"
include(":composeApp")
