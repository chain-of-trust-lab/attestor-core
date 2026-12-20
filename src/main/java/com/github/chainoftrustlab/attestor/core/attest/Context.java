package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.acapy.admin.AgentAdmin;
import com.github.chainoftrustlab.acapy.support.Wait;
import com.github.chainoftrustlab.attestor.core.api.github.GitHubApi;
import com.github.chainoftrustlab.attestor.core.config.Config;

public record Context(Config config, AgentAdmin agent, GitHubApi github, Wait exchange) {
    public static Context of(Config config, Wait.Time time) {
        return new Context(
                config,
                new AgentAdmin(config.agent(), config.agentsDomain(), config.adminKey().value()),
                new GitHubApi(config.githubApi(), config.githubToken().value()),
                Wait.exchange(time)
        );
    }
}
