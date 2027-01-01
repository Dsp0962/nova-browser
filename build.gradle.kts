plugins {
    id("com.android.application") version "9.1.1" apply false
    // AGP 9 has built-in Kotlin; pin its Kotlin Gradle plugin runtime to match
    // the Kotlin 2.4.21 standard library brought in by the current dependencies.
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
}
