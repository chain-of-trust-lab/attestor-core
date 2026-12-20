plugins {
    `java-library`
    `java-test-fixtures`
    `maven-publish`
}

group = "com.github.chain-of-trust-lab"
version = providers.gradleProperty("releaseVersion").getOrElse("0.0.0-SNAPSHOT")
description = "What maintainer-attestor and gatekeeper-attestor share: the run lookup, the provenance credentials and their offer"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
        vendor = JvmVendorSpec.ADOPTIUM
    }
    withSourcesJar()
}

dependencyLocking {
    lockAllConfigurations()
    lockMode = LockMode.STRICT
}

repositories {
    mavenCentral()
    // our packages come only from GitHub Packages: Maven Central is never asked for them
    exclusiveContent {
        forRepositories(
            *listOf("acapy-client").map { name ->
                maven("https://maven.pkg.github.com/chain-of-trust-lab/$name") {
                    credentials {
                        username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                        password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GITHUB_TOKEN")
                    }
                }
            }.toTypedArray()
        )
        filter {
            includeGroup("com.github.chain-of-trust-lab")
        }
    }
}

dependencies {
    api("com.github.chain-of-trust-lab:acapy-client:0.1.0")
    testFixturesApi(testFixtures("com.github.chain-of-trust-lab:acapy-client:0.1.0"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
    systemProperty("jdk.net.hosts.file", layout.projectDirectory.file("src/test/resources/hosts").asFile.path)
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

publishing {
    publications {
        create<MavenPublication>("library") {
            from(components["java"])
            pom {
                name = "attestor-core"
                description = project.description
                url = "https://github.com/chain-of-trust-lab/attestor-core"
                licenses {
                    license {
                        name = "Apache License 2.0"
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                    }
                }
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/chain-of-trust-lab/attestor-core")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
