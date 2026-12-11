// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}

// Optional `build.root=/some/path` in local.properties moves build output off the repo's drive
// (ExFAT drives on macOS sprout ._ files that break Android resource parsing).
val localProps = java.util.Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
localProps.getProperty("build.root")?.let { root ->
    allprojects { layout.buildDirectory.set(file("$root/${project.name}")) }
}