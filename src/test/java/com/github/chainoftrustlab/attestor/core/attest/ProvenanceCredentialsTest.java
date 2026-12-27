package com.github.chainoftrustlab.attestor.core.attest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.attestor.core.config.Command;
import com.github.chainoftrustlab.attestor.core.testing.Examples;
import com.github.chainoftrustlab.attestor.core.testing.Stub;
import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. ProvenanceCredentialsTest.")
class ProvenanceCredentialsTest {
    private Stub stub;
    private final ProvenanceCredentials target = ProvenanceCredentials.INSTANCE;

    @BeforeEach
    void setup() {
        stub = new Stub();
    }

    @AfterEach
    void close() {
        stub.close();
    }

    @DisplayName("T1. GIVEN the maintainer and the example's run and commit, WHEN sourceCommitted, THEN the example under a new id")
    @Test
    void test1() {
        // given
        var expected = Examples.sourceCommitted();
        var maintainer = stub.started(Command.SOURCE_COMMITTED, "maintainer", Examples.MAINTAINER, Examples.REPOSITORY_AGENT).self();
        var commit = expected.at("/credentialSubject/artifact/digest").asText().replaceFirst("^sha1:", "");

        // when
        var actual = target.sourceCommitted(maintainer, Examples.RUN, commit, issuanceDate(expected));

        // then
        then(actual.path("id").asText()).startsWith("urn:uuid:").isNotEqualTo(expected.path("id").asText());
        then(withoutIdAndProof(actual)).isEqualTo(withoutIdAndProof(expected));
    }

    @DisplayName("T2. GIVEN the gatekeeper and the example's Image published, WHEN deploymentAuthorized, THEN the example, linked by the JCS digest")
    @Test
    void test2() {
        // given
        var expected = Examples.deploymentAuthorized();
        var gatekeeper = stub.started(Command.DEPLOYMENT_AUTHORIZED, "gatekeeper", Examples.GATEKEEPER, Examples.REPOSITORY_AGENT).self();

        // when
        var actual = target.deploymentAuthorized(gatekeeper, Examples.RUN, Examples.imagePublished(), issuanceDate(expected));

        // then
        then(withoutIdAndProof(actual)).isEqualTo(withoutIdAndProof(expected));
        then(actual.at("/credentialSubject/previousCredential")).isEqualTo(expected.at("/credentialSubject/previousCredential"));
    }

    @DisplayName("T3. GIVEN a reason, WHEN sourceRejected, THEN the example's Source committed as a rejection with the reason")
    @Test
    void test3() {
        // given
        var expected = withoutIdAndProof(Examples.sourceCommitted());
        ((ArrayNode) expected.path("type")).set(2, "SourceRejected");
        var subject = (ObjectNode) expected.path("credentialSubject");
        subject.put("name", "Source rejected");
        ((ObjectNode) subject.path("artifact")).put("reason", "not my commit");
        var maintainer = stub.started(Command.SOURCE_COMMITTED, "maintainer", Examples.MAINTAINER, Examples.REPOSITORY_AGENT).self();
        var commit = expected.at("/credentialSubject/artifact/digest").asText().replaceFirst("^sha1:", "");

        // when
        var actual = target.sourceRejected(maintainer, Examples.RUN, commit, "not my commit", issuanceDate(Examples.sourceCommitted()));

        // then
        then(withoutIdAndProof(actual)).isEqualTo(expected);
    }

    private static Instant issuanceDate(JsonNode credential) {
        return Instant.parse(credential.path("issuanceDate").asText());
    }

    private static ObjectNode withoutIdAndProof(JsonNode credential) {
        var copy = (ObjectNode) credential.deepCopy();
        copy.remove("id");
        copy.remove("proof");
        return copy;
    }
}
