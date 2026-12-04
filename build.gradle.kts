plugins {
    `java-library`
}

group = providers.gradleProperty("maven_group").get()

base {
    archivesName = providers.gradleProperty("archives_base_name")
}

repositories {
    mavenCentral()
}

java {
    withSourcesJar()

    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.jar {
    val archivesName = base.archivesName
    inputs.property("archivesName", archivesName)

    from("LICENSE") {
        into("META-INF")
        rename { "${it}_${archivesName.get()}" }
    }
}
