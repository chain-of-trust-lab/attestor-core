package com.github.chainoftrustlab.attestor.core.testing;

import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy.Call;
import com.github.chainoftrustlab.acapy.testing.StubAcaPy.Reply;
import com.github.chainoftrustlab.acapy.testing.VirtualTime;
import com.github.chainoftrustlab.attestor.core.attest.Actor;
import com.github.chainoftrustlab.attestor.core.attest.Context;
import com.github.chainoftrustlab.attestor.core.attest.Custodian;
import com.github.chainoftrustlab.attestor.core.attest.Progress;
import com.github.chainoftrustlab.attestor.core.config.Command;
import com.github.chainoftrustlab.attestor.core.config.Config;
import com.github.chainoftrustlab.attestor.core.config.Secret;
import java.util.List;
import java.util.function.Function;

/// The agents and GitHub of one run on a {@link StubAcaPy}, on virtual time. Each host is the first label of its name, so
/// the agent maintainer.verified is scripted as maintainer, and GitHub is {@value #GITHUB} next to the agents.
public final class Stub implements AutoCloseable {
    public static final String GITHUB = "github";
    public static final String REPOSITORY = "chain-of-trust-lab/rest-api";
    public static final String RUN = "19482736105";
    public static final String COMMIT = "32f62178379ee28d915fbbeaa0e2ed2e8cfc4a91";
    public static final String ORGANIZATION = "did:sov:Q9xmwH7kxuXko5rHnNXA3T";

    private final StubAcaPy acapy = new StubAcaPy();
    private final VirtualTime time = new VirtualTime();

    public String domain() {
        return acapy.domain();
    }

    public VirtualTime time() {
        return time;
    }

    public Progress.Started started(Command command, String agent, Did self, Did repositoryAgent) {
        var context = context(command, agent);
        return new Progress.Started(context, new Actor(command.role(), context.agent(), self), new Custodian(repositoryAgent, "c1"));
    }

    public Context context(Command command, String agent) {
        var config = new Config(
                command,
                agent,
                domain(),
                REPOSITORY,
                RUN,
                command == Command.SOURCE_COMMITTED ? COMMIT : "",
                command == Command.DEPLOYMENT_AUTHORIZED ? ORGANIZATION : "",
                "",
                new Secret("key-%s".formatted(agent)),
                new Secret("gh-token"),
                acapy.baseUrl(GITHUB)
        );
        return Context.of(config, time);
    }

    public Stub on(String host, String method, String path, Reply reply) {
        acapy.on(host, method, path, reply);
        return this;
    }

    public Stub on(String host, String method, String path, Function<Call, Reply> reply) {
        acapy.on(host, method, path, reply);
        return this;
    }

    public List<Call> calls(String host, String method, String path) {
        return acapy.calls(host, method, path);
    }

    public Call call(String host, String method, String path) {
        return acapy.call(host, method, path);
    }

    @Override
    public void close() {
        acapy.close();
    }
}
