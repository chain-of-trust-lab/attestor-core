package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy.Reply;
import com.github.chainoftrustlab.attestor.core.config.Command;
import com.github.chainoftrustlab.attestor.core.domain.Role;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import com.github.chainoftrustlab.attestor.core.testing.Stub;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. StartupTest.")
class StartupTest {
    private static final String CONNECTIONS = "/connections";

    private final Stub stub = new Stub();
    private final Startup target = Startup.INSTANCE;

    @AfterEach
    void close() {
        stub.close();
    }

    @DisplayName("T1. GIVEN several connections to the repository agent, WHEN run, THEN uses the newest active one that shows a public DID")
    @Test
    void test1() {
        // given
        publicDid("6StKqB4QruRydr4JA8WQMT");
        stub.on("maintainer", "GET", CONNECTIONS, Reply.ok("""
                {"results": [
                  {"connection_id": "old", "state": "completed", "their_public_did": "BCtYL1m4BLVLmdMRUnuJyK", "created_at": "2026-12-01T00:00:00Z"},
                  {"connection_id": "new", "state": "completed", "their_public_did": "BCtYL1m4BLVLmdMRUnuJyK", "created_at": "2026-12-07T00:00:00Z"},
                  {"connection_id": "newer-pending", "state": "request", "their_public_did": "BCtYL1m4BLVLmdMRUnuJyK",
                   "created_at": "2026-12-08T00:00:00Z"},
                  {"connection_id": "newer-no-did", "state": "completed", "created_at": "2026-12-09T00:00:00Z"}
                ]}"""));

        // when
        var actual = target.run(stub.context(Command.SOURCE_COMMITTED, "maintainer"));

        // then
        then(actual.self().role()).isEqualTo(Role.AUTHORIZED_MAINTAINER);
        then(actual.self().name()).isEqualTo("maintainer");
        then(actual.self().did()).isEqualTo(Did.of("6StKqB4QruRydr4JA8WQMT"));
        then(actual.custodian()).isEqualTo(new Custodian(Did.of("BCtYL1m4BLVLmdMRUnuJyK"), "new"));
        then(stub.call("maintainer", "GET", CONNECTIONS).query()).containsEntry("alias", "repository");
        then(stub.call("maintainer", "GET", CONNECTIONS).headers()).containsEntry("x-api-key", "key-maintainer");
    }

    @DisplayName("T2. GIVEN an agent without a public DID, WHEN run, THEN fails")
    @Test
    void test2() {
        // given
        stub.on("maintainer", "GET", "/wallet/did/public", Reply.ok("{\"result\": null}"));

        // when
        var actual = catchThrowableOfType(Fail.class, () -> target.run(stub.context(Command.SOURCE_COMMITTED, "maintainer")));

        // then
        then(actual).hasMessage(Fail.ofNoPublicDid("maintainer").getMessage());
    }

    @DisplayName("T3. GIVEN no active connection to the repository agent, WHEN run, THEN fails pointing to the bootstrap")
    @Test
    void test3() {
        // given
        publicDid("6StKqB4QruRydr4JA8WQMT");
        stub.on("maintainer", "GET", CONNECTIONS, Reply.ok("""
                {"results": [{"connection_id": "c1", "state": "abandoned", "their_public_did": "BCtYL1m4BLVLmdMRUnuJyK"}]}"""));

        // when
        var actual = catchThrowableOfType(Fail.class, () -> target.run(stub.context(Command.SOURCE_COMMITTED, "maintainer")));

        // then
        then(actual).hasMessage(Fail.ofNoRepositoryConnection("maintainer").getMessage());
    }

    @DisplayName("T4. GIVEN an agent named after its target app, WHEN run, THEN calls that agent's host and names it so")
    @Test
    void test4() {
        // given
        publicDid("6StKqB4QruRydr4JA8WQMT");
        stub.on("maintainer", "GET", CONNECTIONS, Reply.ok("""
                {"results": [
                  {"connection_id": "c1", "state": "completed", "their_public_did": "BCtYL1m4BLVLmdMRUnuJyK", "created_at": "2026-12-01T00:00:00Z"}
                ]}"""));

        // when
        var actual = target.run(stub.context(Command.SOURCE_COMMITTED, "maintainer.verified"));

        // then
        then(actual.self().name()).isEqualTo("maintainer.verified");
        then(stub.call("maintainer", "GET", CONNECTIONS).headers())
                .containsEntry("host", "maintainer.verified.%s".formatted(stub.domain()))
                .containsEntry("x-api-key", "key-maintainer.verified");
    }

    private void publicDid(String did) {
        stub.on("maintainer", "GET", "/wallet/did/public", Reply.ok("{\"result\": {\"did\": \"%s\"}}".formatted(did)));
    }
}
