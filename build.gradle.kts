plugins {
    `java-library`
}

group = providers.gradleProperty("maven_group").get()

base {
    archivesName = providers.gradleProperty("archives_base_name")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

val mockitoAgent = configurations.dependencyScope("mockitoAgent")
val mockitoAgentClasspath = configurations.resolvable("mockitoAgentClasspath") {
    extendsFrom(mockitoAgent)
}

dependencies {
    api("io.papermc.paper:paper-api:${providers.gradleProperty("paper_api_version").get()}")

    testImplementation(platform("org.junit:junit-bom:${providers.gradleProperty("junit_version").get()}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("com.google.jimfs:jimfs:${providers.gradleProperty("jimfs_version").get()}")
    testImplementation("org.mockito:mockito-core:${providers.gradleProperty("mockito_version").get()}")
    testImplementation("org.mockito:mockito-junit-jupiter:${providers.gradleProperty("mockito_version").get()}")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    mockitoAgent("org.mockito:mockito-core:${providers.gradleProperty("mockito_version").get()}") { isTransitive = false }
}

java {
    withSourcesJar()

    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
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

tasks.test {
    useJUnitPlatform()

    jvmArgumentProviders.add(JavaAgent(files(mockitoAgentClasspath)))
    jvmArgs("-Xshare:off")
}

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        tags(
            "apiNote:a:API Note:",
            "implSpec:a:Implementation Requirements:",
            "implNote:a:Implementation Note:"
        )
    }
}

class JavaAgent(@get:Classpath val jar: FileCollection) : CommandLineArgumentProvider {
    override fun asArguments(): Iterable<String> = listOf("-javaagent:${jar.singleFile.absolutePath}")
}
