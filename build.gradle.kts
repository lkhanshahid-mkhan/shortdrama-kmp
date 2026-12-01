// Root build file uses a buildscript classpath (instead of the Gradle Plugin Portal)
// because the sandbox proxy resets connections to plugins.gradle.org for Java clients.
buildscript {
    repositories {
        maven { url = uri("/home/hatch/workspace/tooling/local-maven-repo") }
        maven { url = uri("/home/hatch/workspace/shortdrama-kmp/local-repo") }
        google()
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.20")
        classpath("com.android.tools.build:gradle:8.5.2")
        classpath("org.jetbrains.compose:compose-gradle-plugin:1.7.3")
        classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.0.20")
    }
}
