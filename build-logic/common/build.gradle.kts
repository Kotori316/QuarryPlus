plugins {
    `kotlin-dsl`
}

repositories {
    maven {
        name = "GoogleMirror"
        url = uri("https://maven-central.storage-download.googleapis.com/maven2")
    }
    maven { url = uri("https://maven.kotori316.com") }
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    mapOf(
        "com.kotori316.plugin.cf" to libs.versions.plugin.cf.get(),
        "me.modmuss50.mod-publish-plugin" to libs.versions.plugin.publish.all.get(),
    ).forEach { (name, version) ->
        implementation("$name:$name.gradle.plugin:$version")
    }
}
