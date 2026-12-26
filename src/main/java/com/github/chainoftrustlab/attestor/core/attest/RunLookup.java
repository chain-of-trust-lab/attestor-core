package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.attestor.core.domain.PipelineRun;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import com.github.chainoftrustlab.attestor.core.support.Sha256;

public enum RunLookup {
    INSTANCE;

    public Progress.RunFound run(Progress.Started started) {
        var config = started.context().config();
        var github = started.context().github();
        var run = github.run(config.repository(), config.runId());
        var runUrl = "%s/actions/runs/%s".formatted(config.repositoryUrl(), config.runId());

        if (run.finished()) throw Fail.ofRunFinished(runUrl, run.conclusion());

        if (!config.commit().isEmpty() && !run.headSha().equals(config.commit())) {
            throw Fail.ofRunOfAnotherCommit(runUrl, run.headSha(), config.commit());
        }

        var workflow = github.content(config.repository(), run.workflow(), run.headSha());
        var pipelineRun = new PipelineRun(
                config.repositoryUrl(),
                run.workflow(),
                Sha256.digest(workflow),
                config.runId(),
                String.valueOf(run.runAttempt())
        );
        System.out.printf("run %s builds %s with %s (%s)%n", pipelineRun.location(), run.headSha(), run.workflow(), pipelineRun.workflowDigest());

        return new Progress.RunFound(started, pipelineRun);
    }
}
