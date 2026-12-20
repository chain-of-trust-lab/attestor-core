package com.github.chainoftrustlab.attestor.core.attest;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.acapy.AcaPyFail;
import com.github.chainoftrustlab.acapy.support.Wait;
import com.github.chainoftrustlab.acapy.testing.Data;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy.Reply;
import com.github.chainoftrustlab.attestor.core.config.Command;
import com.github.chainoftrustlab.attestor.core.domain.CredentialType;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import com.github.chainoftrustlab.attestor.core.testing.Examples;
import com.github.chainoftrustlab.attestor.core.testing.Stub;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.github.chainoftrustlab.acapy.support.Json.obj;
import static org.assertj.core.api.BDDAssertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. CredentialOfferTest.")
class CredentialOfferTest {
    private static final String RECORD = "/issue-credential-2.0/records/x1";
    private static final CredentialType TYPE = CredentialType.SOURCE_COMMITTED;

    private final Stub stub = new Stub();
    private final CredentialOffer target = CredentialOffer.INSTANCE;

    @AfterEach
    void close() {
        stub.close();
    }

    @DisplayName("T1. GIVEN repository-controller decides in its next pass, WHEN run, THEN waits for done and returns the signed credential")
    @Test
    void test1() {
        // given
        var signed = Examples.sourceCommitted();
        offered();
        var checks = new int[1];
        stub.on("maintainer", "GET", RECORD, _ -> {
            var state = ++checks[0] < 4 ? "offer-sent" : "done";
            return Reply.ok(obj("cred_ex_record", obj("state", state, "by_format", obj("cred_issue", obj("ld_proof", signed)))).toString());
        });

        // when
        var actual = target.run(started(), TYPE, Examples.RUN, unsigned());

        // then
        then(actual.credential()).isEqualTo(signed);
        then(stub.time().elapsed()).isEqualTo(Duration.ofSeconds(9));
        var offer = Data.parse(stub.call("maintainer", "POST", "/issue-credential-2.0/send-offer").body());
        then(offer.path("comment").asText()).isEqualTo("SourceCommittedCredential of %s".formatted(Examples.RUN.id()));
    }

    @DisplayName("T2. GIVEN repository-controller refuses the credential, WHEN run, THEN fails with its reason")
    @Test
    void test2() {
        // given
        offered();
        stub.on("maintainer", "GET", RECORD, Reply.ok("""
                {"cred_ex_record": {"state": "abandoned", "error_msg": "the run already has credentials"}}"""));

        // when
        var actual = catchThrowableOfType(Fail.class, () -> target.run(started(), TYPE, Examples.RUN, unsigned()));

        // then
        then(actual).hasMessage(Fail.ofOfferRejected(TYPE.term(), "the run already has credentials").getMessage());
    }

    @DisplayName("T3. GIVEN no decision, WHEN run, THEN fails after the timeout, asking about repository-controller")
    @Test
    void test3() {
        // given
        offered();
        stub.on("maintainer", "GET", RECORD, Reply.ok("{\"cred_ex_record\": {\"state\": \"offer-sent\"}}"));

        // when
        var actual = catchThrowableOfType(AcaPyFail.class, () -> target.run(started(), TYPE, Examples.RUN, unsigned()));

        // then
        var expected = AcaPyFail.ofTimeout(Wait.EXCHANGE_TIMEOUT_SECONDS, "repository-controller to decide on the %s".formatted(TYPE.term()));
        then(actual).hasMessage(expected.getMessage());
    }

    private void offered() {
        stub.on("maintainer", "POST", "/issue-credential-2.0/send-offer", Reply.ok("{\"cred_ex_id\": \"x1\"}"));
    }

    private Progress.Started started() {
        return stub.started(Command.SOURCE_COMMITTED, "maintainer", Examples.MAINTAINER, Examples.REPOSITORY_AGENT);
    }

    private static ObjectNode unsigned() {
        var credential = Examples.sourceCommitted();
        credential.remove("proof");
        return credential;
    }
}
