package com.github.chainoftrustlab.attestor.core.config;

import com.github.chainoftrustlab.attestor.core.api.github.GitHubApi;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.BDDAssertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. ConfigTest.")
class ConfigTest {
    private static final String COMMIT = "32f62178379ee28d915fbbeaa0e2ed2e8cfc4a91";
    private static final String ORGANIZATION = "did:sov:Q9xmwH7kxuXko5rHnNXA3T";
    private static final String AGENT_NAME = "an agent name, e.g. maintainer.verified";
    private static final Map<String, String> ENV = Map.of("GH_TOKEN", "gh-secret");
    private static final String MAINTAINER_USAGE = "java -jar maintainer-attestor.jar --agent <name> --agents-domain <domain> "
            + "--repository <owner/repo> --run <run id> --commit <sha> [--reject <reason>]";
    private static final String GATEKEEPER_USAGE = "java -jar gatekeeper-attestor.jar --agent <name> --agents-domain <domain> "
            + "--repository <owner/repo> --run <run id> --organization <did:sov:...>";

    @DisplayName("T1. GIVEN the maintainer's options, WHEN read, THEN reads the options, the key and the token")
    @Test
    void test1() {
        // given
        var args = sourceCommitted("--commit", COMMIT);

        // when
        var actual = Config.read(Command.SOURCE_COMMITTED, args, stdin("key-secret\n"), ENV);

        // then
        then(actual).isEqualTo(new Config(
                Command.SOURCE_COMMITTED,
                "maintainer.verified",
                "goyes.info",
                "chain-of-trust-lab/app-verified",
                "19482736105",
                COMMIT,
                "",
                "",
                new Secret("key-secret"),
                new Secret("gh-secret"),
                GitHubApi.URL
        ));
        then(actual.repositoryUrl()).isEqualTo("https://github.com/chain-of-trust-lab/app-verified");
    }

    @DisplayName("T2. GIVEN the gatekeeper's options, WHEN read, THEN reads the organization")
    @Test
    void test2() {
        // given
        String[] args = {
                "--agent", "gatekeeper.verified",
                "--agents-domain", "goyes.info",
                "--repository", "chain-of-trust-lab/app-verified",
                "--run", "19482736105",
                "--organization", ORGANIZATION
        };

        // when
        var actual = Config.read(Command.DEPLOYMENT_AUTHORIZED, args, stdin("key-secret"), ENV);

        // then
        then(actual.command()).isEqualTo(Command.DEPLOYMENT_AUTHORIZED);
        then(actual.organization()).isEqualTo(ORGANIZATION);
        then(actual.commit()).isEmpty();
    }

    @DisplayName("T3. WHEN read with wrong arguments, THEN fails with the usage")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test3(String name, Command command, String[] args, String expected) {
        // when
        var actual = catchThrowableOfType(Fail.class, () -> Config.read(command, args, stdin("key"), ENV));

        // then
        then(actual).hasMessage(Fail.ofUsage(expected).getMessage());
    }

    private static Stream<Arguments> test3() {
        var maintainer = Command.SOURCE_COMMITTED;
        var oldCommandFirst = Stream
                .concat(Stream.of("source-committed"), Stream.of(sourceCommitted("--commit", COMMIT)))
                .toArray(String[]::new);
        return Stream.of(
                Arguments.of("no options", maintainer, new String[]{}, MAINTAINER_USAGE),
                Arguments.of("the command of the old attestor first", maintainer, oldCommandFirst, MAINTAINER_USAGE),
                Arguments.of("missing --commit", maintainer, sourceCommitted(), MAINTAINER_USAGE),
                Arguments.of("an option of the other attestor", maintainer, sourceCommitted("--commit", COMMIT, "--organization", ORGANIZATION),
                        MAINTAINER_USAGE),
                Arguments.of("an option without a value", maintainer, sourceCommitted("--commit"), MAINTAINER_USAGE),
                Arguments.of("the gatekeeper without --organization", Command.DEPLOYMENT_AUTHORIZED, sourceCommitted(), GATEKEEPER_USAGE)
        );
    }

    @DisplayName("T4. WHEN read with an invalid value, THEN fails naming the option and what it should be")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test4(String name, Command command, String[] args, Fail expected) {
        // when
        var actual = catchThrowableOfType(Fail.class, () -> Config.read(command, args, stdin("key"), ENV));

        // then
        then(actual).hasMessage(expected.getMessage());
    }

    private static Stream<Arguments> test4() {
        var badRun = sourceCommitted("--commit", COMMIT);
        badRun[7] = "latest";
        var badRepository = sourceCommitted("--commit", COMMIT);
        badRepository[5] = "https://github.com/chain-of-trust-lab/app-verified";
        var maintainer = Command.SOURCE_COMMITTED;
        String[] badOrganization = {
                "--agent", "gatekeeper.verified",
                "--agents-domain", "goyes.info",
                "--repository", "chain-of-trust-lab/app-verified",
                "--run", "19482736105",
                "--organization", "Q9xmwH7kxuXko5rHnNXA3T"
        };

        return Stream.of(
                Arguments.of("agent name ending in a dot", maintainer, withAgent("maintainer."),
                        Fail.ofInvalidOption("--agent", "maintainer.", AGENT_NAME)),
                Arguments.of("agent name with an empty label", maintainer, withAgent("maintainer..verified"),
                        Fail.ofInvalidOption("--agent", "maintainer..verified", AGENT_NAME)),
                Arguments.of("agent name in upper case", maintainer, withAgent("Maintainer.Verified"),
                        Fail.ofInvalidOption("--agent", "Maintainer.Verified", AGENT_NAME)),
                Arguments.of("short commit", maintainer, sourceCommitted("--commit", "32f6217"),
                        Fail.ofInvalidOption("--commit", "32f6217", "a full commit sha")),
                Arguments.of("a blank reason", maintainer, sourceCommitted("--commit", COMMIT, "--reject", " "),
                        Fail.ofInvalidOption("--reject", " ", "the reason for the rejection")),
                Arguments.of("run not a number", maintainer, badRun, Fail.ofInvalidOption("--run", "latest", "a workflow run id")),
                Arguments.of("repository as a URL", maintainer, badRepository, Fail.ofInvalidOption("--repository", badRepository[5],
                        "owner/repo, e.g. chain-of-trust-lab/app-verified")),
                Arguments.of("bare organization DID", Command.DEPLOYMENT_AUTHORIZED, badOrganization,
                        Fail.ofInvalidOption("--organization", "Q9xmwH7kxuXko5rHnNXA3T", "a did:sov DID"))
        );
    }

    @DisplayName("T5. GIVEN no admin API key on stdin, WHEN read, THEN fails without the usage hiding the reason")
    @Test
    void test5() {
        // given
        var args = sourceCommitted("--commit", COMMIT);

        // when
        var actual = catchThrowableOfType(Fail.class, () -> Config.read(Command.SOURCE_COMMITTED, args, stdin("\n"), ENV));

        // then
        then(actual).hasMessage(Fail.ofMissingAdminKey(MAINTAINER_USAGE).getMessage());
    }

    @DisplayName("T6. GIVEN no GH_TOKEN, WHEN read, THEN fails")
    @Test
    void test6() {
        // given
        var args = sourceCommitted("--commit", COMMIT);

        // when
        var actual = catchThrowableOfType(Fail.class, () -> Config.read(Command.SOURCE_COMMITTED, args, stdin("key"), Map.of()));

        // then
        then(actual).hasMessage(Fail.ofMissingGitHubToken().getMessage());
    }

    @DisplayName("T7. WHEN toString, THEN shows neither the admin API key nor the token")
    @Test
    void test7() {
        // given
        var config = Config.read(Command.SOURCE_COMMITTED, sourceCommitted("--commit", COMMIT), stdin("key-secret"), ENV);

        // when
        var actual = config.toString();

        // then
        then(actual)
                .doesNotContain("key-secret")
                .doesNotContain("gh-secret")
                .contains("SOURCE_COMMITTED", "maintainer.verified", COMMIT);
    }

    @DisplayName("T8. GIVEN an agent name, WHEN read, THEN keeps it as given")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test8(String name, String agent) {
        // when
        var actual = Config.read(Command.SOURCE_COMMITTED, withAgent(agent), stdin("key"), ENV);

        // then
        then(actual.agent()).isEqualTo(agent);
    }

    private static Stream<Arguments> test8() {
        return Stream.of(
                Arguments.of("a shared agent", "organization"),
                Arguments.of("the Maintainer of app-verified", "maintainer.verified"),
                Arguments.of("the Maintainer of app-peer", "maintainer.peer"),
                Arguments.of("a label with a digit and a hyphen", "gatekeeper.app-2")
        );
    }

    @DisplayName("T9. GIVEN --reject, WHEN read, THEN reads the reason")
    @Test
    void test9() {
        // given
        var args = sourceCommitted("--commit", COMMIT, "--reject", "not my commit");

        // when
        var actual = Config.read(Command.SOURCE_COMMITTED, args, stdin("key"), ENV);

        // then
        then(actual.reason()).isEqualTo("not my commit");
    }

    private static String[] withAgent(String agent) {
        var args = sourceCommitted("--commit", COMMIT);
        args[1] = agent;
        return args;
    }

    private static String[] sourceCommitted(String... more) {
        var common = Stream.of(
                "--agent", "maintainer.verified",
                "--agents-domain", "goyes.info",
                "--repository", "chain-of-trust-lab/app-verified",
                "--run", "19482736105"
        );
        return Stream
                .concat(common, Stream.of(more))
                .toArray(String[]::new);
    }

    private static InputStream stdin(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }
}
