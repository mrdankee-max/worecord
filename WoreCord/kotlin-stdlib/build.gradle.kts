import com.worecord.gradle.SensitiveWoreCordApi
import com.worecord.gradle.task.CompileDexTask

plugins {
    alias(libs.plugins.android.library)
}

// Boilerplate unused config
android {
    namespace = "com.worecord"
    compileSdk = 36

    defaultConfig {
        minSdk = 21
    }
}

val dexArtifacts by configurations.registering
val intermediates = project.layout.buildDirectory.dir("intermediates")

dependencies {
    dexArtifacts(libs.kotlin.stdlib)
}

val compileDexTask = tasks.register("compileDex", CompileDexTask::class) {
    group = "worecord-internal"

    @OptIn(SensitiveWoreCordApi::class)
    scanDependencies = false

    outputDir.set(intermediates.map { it.dir("dex") })
    input.from(dexArtifacts.map { configuration ->
        configuration.incoming
            .artifactView {
                attributes.attribute(
                    ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE,
                    ArtifactTypeDefinition.JAR_TYPE)
            }
            .files
    })
}

tasks.register("make", Copy::class.java) {
    group = "worecord"

    from(compileDexTask.map { it.outputDir.file("classes.dex") })
    into(project.layout.buildDirectory.dir("outputs"))
    rename { "kotlin.dex" }
}
