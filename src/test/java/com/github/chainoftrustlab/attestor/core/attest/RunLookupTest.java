package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy.Reply;
import com.github.chainoftrustlab.attestor.core.config.Command;
import com.github.chainoftrustlab.attestor.core.domain.PipelineRun;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import com.github.chainoftrustlab.attestor.core.support.Sha256;
import com.github.chainoftrustlab.attestor.core.testing.Stub;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. RunLookupTest.")
class RunLookupTest {
    private static final String RUN_PATH = "/repos/%s/actions/runs/%s".formatted(Stub.REPOSITORY, Stub.RUN);
    private static final String WORKFLOW_PATH = "/repos/%s/contents/.github/workflows/pipeline.yml".formatted(Stub.REPOSITORY);
    private static final byte[] WORKFLOW = "name: Delivery Pipeline\n".getBytes(StandardCharsets.UTF_8);
    private static final String RUN_URL = "https://github.com/%s/actions/runs/%s".formatted(Stub.REPOSITORY, Stub.RUN);

    private final Stub stub = new Stub();
    private final RunLookup target = RunLookup.INSTANCE;

    @AfterEach
    void close() {
        stub.close();
    }

    @DisplayName("T1. GIVEN a running attempt of the commit, WHEN run, THEN builds the pipeline run from it and its workflow file at that commit")
    @Test
    void test1() {
        // given
        run(Stub.COMMIT, "in_progress", "", ".github/workflows/pipeline.yml@refs/heads/main");
        stub.on(Stub.GITHUB, "GET", WORKFLOW_PATH, Reply.bytes(WORKFLOW));

        // when
        var actual = target.run(started(Command.SOURCE_COMMITTED));

        // then
        then(actual.run()).isEqualTo(new PipelineRun(
                "https://github.com/chain-of-trust-lab/rest-api",
                ".github/workflows/pipeline.yml",
                Sha256.digest(WORKFLOW),
                Stub.RUN,
                "2"
        ));
        var workflowCall = stub.call(Stub.GITHUB, "GET", WORKFLOW_PATH);
        then(workflowCall.query()).containsEntry("ref", Stub.COMMIT);
        then(workflowCall.headers())
                .containsEntry("accept", "application/vnd.github.raw")
                .containsEntry("authorization", "Bearer gh-token");
    }

    @DisplayName("T2. GIVEN a run of another commit, WHEN the maintainer runs it, THEN fails: the maintainer attests only their commit")
    @Test
    void test2() {
        // given
        run("1111111111111111111111111111111111111111", "in_progress", "", ".github/workflows/pipeline.yml");

        // when
        var actual = catchThrowableOfType(Fail.class, () -> target.run(started(Command.SOURCE_COMMITTED)));

        // then
        then(actual).hasMessage(Fail.ofRunOfAnotherCommit(RUN_URL, "1111111111111111111111111111111111111111", Stub.COMMIT).getMessage());
        then(stub.calls(Stub.GITHUB, "GET", WORKFLOW_PATH)).isEmpty();
    }

    @DisplayName("T3. GIVEN a finished run, WHEN run, THEN fails: nothing waits for the credential any more")
    @Test
    void test3() {
        // given
        run(Stub.COMMIT, "completed", "failure", ".github/workflows/pipeline.yml");

        // when
        var actual = catchThrowableOfType(Fail.class, () -> target.run(started(Command.DEPLOYMENT_AUTHORIZED)));

        // then
        then(actual).hasMessage(Fail.ofRunFinished(RUN_URL, "failure").getMessage());
    }

    @DisplayName("T4. GIVEN the gatekeeper, WHEN run, THEN takes the run's commit without one of its own")
    @Test
    void test4() {
        // given
        run("1111111111111111111111111111111111111111", "in_progress", "", ".github/workflows/pipeline.yml");
        stub.on(Stub.GITHUB, "GET", WORKFLOW_PATH, Reply.bytes(WORKFLOW));

        // when
        var actual = target.run(started(Command.DEPLOYMENT_AUTHORIZED));

        // then
        then(actual.run().location()).isEqualTo("%s/attempts/2".formatted(RUN_URL));
        then(stub.call(Stub.GITHUB, "GET", WORKFLOW_PATH).query()).containsEntry("ref", "1111111111111111111111111111111111111111");
    }

    private void run(String headSha, String status, String conclusion, String path) {
        stub.on(Stub.GITHUB, "GET", RUN_PATH, Reply.ok("""
                {"id": %s, "run_attempt": 2, "head_sha": "%s", "path": "%s", "status": "%s", "conclusion": "%s"}"""
                .formatted(Stub.RUN, headSha, path, status, conclusion)));
    }

    private Progress.Started started(Command command) {
        var agent = command == Command.DEPLOYMENT_AUTHORIZED ? "gatekeeper" : "maintainer";
        return stub.started(command, agent, Did.of("Self111111111111111111"), Did.of("BCtYL1m4BLVLmdMRUnuJyK"));
    }
}
