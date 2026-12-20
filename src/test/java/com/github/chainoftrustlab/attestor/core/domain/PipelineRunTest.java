package com.github.chainoftrustlab.attestor.core.domain;

import com.github.chainoftrustlab.attestor.core.testing.Examples;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. PipelineRunTest.")
class PipelineRunTest {
    @DisplayName("T1. GIVEN the example run, WHEN json, THEN it is the pipelineRun the example credentials name")
    @Test
    void test1() {
        // given
        var target = Examples.RUN;

        // when
        var actual = target.json();

        // then
        then(actual).isEqualTo(Examples.imagePublished().at("/credentialSubject/pipelineRun"));
        then(actual.toString()).startsWith("{\"id\":\"https://github.com/chain-of-trust-lab/rest-api/actions/runs/19482736105/attempts/1\"");
    }
}
