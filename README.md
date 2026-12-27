# attestor-core

attestor-core is the Java library that the two attestors of the master thesis "Enhancing Software Supply Chain Security
Through Verifiable Identity Chains and Impersonation Prevention" at TU Berlin share.
[maintainer-attestor](https://github.com/chain-of-trust-lab/maintainer-attestor) issues Source committed or Source
rejected, and
[gatekeeper-attestor](https://github.com/chain-of-trust-lab/gatekeeper-attestor) issues Deployment authorized. In the
evaluation, they are the humans of the Delivery Pipeline: each attestor holds the agent of one person.

It holds what both do: read the options, find the agent's connection to the repository agent, look up the pipeline
run on GitHub, lay out the provenance credential and offer it to the repository agent. The calls to the agents go
through [acapy-client](https://github.com/chain-of-trust-lab/acapy-client).

## Usage

The package is in GitHub Packages, which needs a token even to read a public package. Set `gpr.user` and `gpr.token`
in `~/.gradle/gradle.properties`, or `GITHUB_ACTOR` and `GITHUB_TOKEN`, as acapy-client's README describes. Add both
repositories, since attestor-core brings acapy-client with it:

```kotlin
repositories {
    mavenCentral()
    exclusiveContent {
        forRepositories(
            *listOf("attestor-core", "acapy-client").map { name ->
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
    implementation("com.github.chain-of-trust-lab:attestor-core:<version>")
    testImplementation(testFixtures("com.github.chain-of-trust-lab:attestor-core:<version>"))
}
```

The test fixtures hold `Stub`, the agents and GitHub of one run, and `Examples`, signed credentials of one run.

## Build and release

```shell
./gradlew test
```

A tag `vX.Y.Z` runs the release workflow. It runs the tests, publishes `com.github.chain-of-trust-lab:attestor-core:X.Y.Z`
with its sources and test fixtures to GitHub Packages, and creates the GitHub release.

## License

[Apache License 2.0](LICENSE)
