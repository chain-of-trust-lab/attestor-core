package com.github.chainoftrustlab.attestor.core.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import static com.github.chainoftrustlab.acapy.support.Json.obj;

public record PipelineRun(
        String repository,
        String workflow,
        String workflowDigest,
        String runId,
        String runAttempt
) {
    private static final String JOB = "job";

    public String location() {
        return "%s/actions/runs/%s/attempts/%s".formatted(repository, runId, runAttempt);
    }

    /// the pipeline a credential of this type names: the run and the job of its step
    public ObjectNode json(CredentialType type) {
        return pipeline(obj("id", type.jobId(), "name", type.jobName()));
    }

    /// whether the pipeline a credential names is this run: every job of the run counts, as each step runs in its own
    public boolean sameRunAs(JsonNode pipeline) {
        var actual = pipeline.deepCopy();

        if (actual instanceof ObjectNode object) object.remove(JOB);

        return pipeline(null).equals(actual);
    }

    private ObjectNode pipeline(ObjectNode job) {
        var pipeline = obj(
                "id", runId,
                "repository", repository,
                "location", location(),
                "attempt", runAttempt
        );

        if (job != null) pipeline.set(JOB, job);
        pipeline.set("workflow", obj("filename", workflow, "digest", workflowDigest));

        return pipeline;
    }
}
