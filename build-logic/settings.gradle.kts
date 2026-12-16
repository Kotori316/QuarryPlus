pluginManagement {
    repositories {
        maven {
            name = "GoogleMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

include("common")
