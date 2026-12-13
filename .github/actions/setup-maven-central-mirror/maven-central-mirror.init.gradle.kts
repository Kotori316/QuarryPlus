// Gradle init script: resolve Maven Central through Google's mirror.
// GitHub-hosted runners share IP addresses, so direct access to repo.maven.apache.org often fails with "429 Too Many Requests".
// Only the Maven Central repository is redirected. Other repositories (including the Gradle Plugin Portal) are left as they are.
// See https://blog.gradle.org/maven-central-mirror
val mirrorUrl = "https://maven-central.storage-download.googleapis.com/maven2/"
val mavenCentralUrls = setOf("https://repo.maven.apache.org/maven2", "https://repo1.maven.org/maven2")

fun redirectMavenCentral(repositories: RepositoryHandler) {
    repositories.withType<MavenArtifactRepository>().configureEach {
        if (url.toString().trimEnd('/') in mavenCentralUrls) {
            setUrl(mirrorUrl)
        }
    }
}

settingsEvaluated {
    redirectMavenCentral(pluginManagement.repositories)
    redirectMavenCentral(dependencyResolutionManagement.repositories)
}

allprojects {
    redirectMavenCentral(repositories)
    buildscript {
        redirectMavenCentral(repositories)
    }
}
