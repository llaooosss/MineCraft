pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        maven("https://repo1.maven.org/maven2/")
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://repo1.maven.org/maven2/")
        mavenCentral()
    }
}

rootProject.name = "iot-fabric-proto"
