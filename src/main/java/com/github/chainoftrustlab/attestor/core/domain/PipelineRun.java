package com.github.chainoftrustlab.attestor.core.domain;

import com.fasterxml.jackson.databind.node.ObjectNode;

import static com.github.chainoftrustlab.acapy.support.Json.obj;

public record PipelineRun(
        String repository,
        String workflow,
        String workflowDigest,
        String runId,
        String runAttempt
) {
    public String id() {
        return "%s/actions/runs/%s/attempts/%s".formatted(repository, runId, runAttempt);
    }

    public ObjectNode json() {
        return obj(
                "id", id(),
                "repository", repository,
                "workflow", workflow,
                "workflowDigest", workflowDigest,
                "runId", runId,
                "runAttempt", runAttempt
        );
    }
}
