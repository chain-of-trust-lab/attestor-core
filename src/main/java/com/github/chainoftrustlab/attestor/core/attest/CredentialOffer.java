package com.github.chainoftrustlab.attestor.core.attest;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.acapy.dto.CredExRecord;
import com.github.chainoftrustlab.attestor.core.domain.CredentialType;
import com.github.chainoftrustlab.attestor.core.domain.PipelineRun;
import com.github.chainoftrustlab.attestor.core.domain.Vocabulary;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import com.github.chainoftrustlab.attestor.core.support.Jcs;
import java.util.concurrent.atomic.AtomicReference;

import static com.github.chainoftrustlab.acapy.support.Json.obj;

public enum CredentialOffer {
    INSTANCE;

    public Progress.Issued run(Progress.Started started, CredentialType type, PipelineRun run, ObjectNode credential) {
        var agent = started.self().agent();
        var offer = obj(
                "connection_id", started.custodian().connectionId(),
                "auto_issue", true,
                "auto_remove", false,
                "comment", "%s of %s".formatted(type.term(), run.location()),
                "filter", obj("ld_proof", obj(
                        "credential", credential,
                        "options", obj("proofType", Vocabulary.PROOF_TYPE)
                ))
        );
        var custodian = started.custodian().did().sov();
        System.out.printf("offering the %s %s to the repository agent %s%n", type.term(), credential.path("id").asText(), custodian);
        var credExId = agent.issueCredential().sendOffer(offer).credExId();

        var record = new AtomicReference<>(CredExRecord.NONE);
        started.context().exchange().require("repository-controller to decide on the %s".formatted(type.term()), () -> {
            record.set(agent.issueCredential().record(credExId));
            var state = record.get().state();

            if (state.equals("abandoned")) throw Fail.ofOfferRejected(type.term(), record.get().rejection());

            return state.equals("done");
        });

        var issued = record.get().issued();
        System.out.printf("issued the %s %s, digest %s%n", type.term(), issued.path("id").asText(), Jcs.digest(issued));

        return new Progress.Issued(issued);
    }
}
