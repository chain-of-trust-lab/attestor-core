package com.github.chainoftrustlab.attestor.core.attest;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.chainoftrustlab.attestor.core.domain.PipelineRun;

public sealed interface Progress {
    record Started(Context context, Actor self, Custodian custodian) implements Progress {}

    record RunFound(Started started, PipelineRun run) implements Progress {}

    record Verified(RunFound found, JsonNode predecessor) implements Progress {}

    record Issued(JsonNode credential) implements Progress {}
}
