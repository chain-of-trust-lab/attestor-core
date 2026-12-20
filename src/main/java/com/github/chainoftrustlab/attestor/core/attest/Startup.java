package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.dto.Connection;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import java.util.Comparator;

public enum Startup {
    INSTANCE;

    static final String REPOSITORY_CONNECTION_ALIAS = "repository";

    public Progress.Started run(Context context) {
        var agent = context.agent();
        var self = agent.wallet().didPublic();

        if (self.isEmpty()) throw Fail.ofNoPublicDid(agent.name());

        var connection = agent.connections().withAlias(REPOSITORY_CONNECTION_ALIAS)
                .stream()
                .filter(Connection::active)
                .filter(c -> !c.theirPublicDid().isEmpty())
                .max(Comparator.comparing(Connection::createdAt))
                .orElseThrow(() -> Fail.ofNoRepositoryConnection(agent.name()));

        var actor = new Actor(context.config().command().role(), agent, Did.of(self));
        var custodian = new Custodian(Did.of(connection.theirPublicDid()), connection.connectionId());
        System.out.printf("%s (%s), connected to the repository agent %s%n", actor.name(), actor.did().sov(), custodian.did().sov());

        return new Progress.Started(context, actor, custodian);
    }
}
