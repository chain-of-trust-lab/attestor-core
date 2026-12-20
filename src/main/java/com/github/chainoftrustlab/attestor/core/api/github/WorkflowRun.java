package com.github.chainoftrustlab.attestor.core.api.github;

import static com.github.chainoftrustlab.acapy.support.Json.orEmpty;

/// @param path       the workflow file, e.g. .github/workflows/pipeline.yml, sometimes followed by @ and the ref
public record WorkflowRun(
        long id,
        int runAttempt,
        String headSha,
        String path,
        String status,
        String conclusion
) {
    public WorkflowRun {
        headSha = orEmpty(headSha);
        path = orEmpty(path);
        status = orEmpty(status);
        conclusion = orEmpty(conclusion);
    }

    public String workflow() {
        return path.split("@", 2)[0];
    }

    public boolean finished() {
        return status.equals("completed");
    }
}
