package com.github.chainoftrustlab.attestor.core.domain;

import com.github.chainoftrustlab.attestor.core.testing.Examples;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. PipelineRunTest.")
class PipelineRunTest {
    private final PipelineRun target = Examples.RUN;

    @DisplayName("T1. GIVEN the example run, WHEN json of a type, THEN it is the pipeline the example credential of that type names")
    @Test
    void test1() {
        // when
        var published = target.json(CredentialType.IMAGE_PUBLISHED);
        var authorized = target.json(CredentialType.DEPLOYMENT_AUTHORIZED);

        // then
        then(published).isEqualTo(Examples.imagePublished().at("/credentialSubject/pipeline"));
        then(authorized).isEqualTo(Examples.deploymentAuthorized().at("/credentialSubject/pipeline"));
        then(published.toString()).startsWith("{\"id\":\"19482736105\",\"repository\":\"https://github.com/chain-of-trust-lab/rest-api\"");
    }

    @DisplayName("T2. GIVEN the pipeline of another job of the same run, WHEN sameRunAs, THEN true")
    @Test
    void test2() {
        // given
        var pipeline = target.json(CredentialType.SOURCE_COMMITTED);

        // when
        var actual = target.sameRunAs(pipeline);

        // then
        then(actual).isTrue();
    }

    @DisplayName("T3. GIVEN the pipeline of another attempt, WHEN sameRunAs, THEN false")
    @Test
    void test3() {
        // given
        var pipeline = target.json(CredentialType.IMAGE_PUBLISHED);
        pipeline.put("attempt", "2");

        // when
        var actual = target.sameRunAs(pipeline);

        // then
        then(actual).isFalse();
    }
}
