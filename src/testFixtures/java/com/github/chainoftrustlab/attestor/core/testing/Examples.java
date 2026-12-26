package com.github.chainoftrustlab.attestor.core.testing;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.testing.Data;
import com.github.chainoftrustlab.attestor.core.domain.PipelineRun;

import static com.github.chainoftrustlab.acapy.support.Json.arr;
import static com.github.chainoftrustlab.acapy.support.Json.obj;

public final class Examples {
    public static final Did REPOSITORY_AGENT = Did.of("did:sov:Y1FG4WVVc4hSXfqyTD51a6");
    public static final Did MAINTAINER = Did.of("did:sov:VYThQqghPQKZrDNCTw4oH6");
    public static final Did GATEKEEPER = Did.of("did:sov:15VKS38YWGtMq6dcKbUx5Q");
    public static final String ORGANIZATION = Stub.ORGANIZATION;
    public static final String REPOSITORY_URL = "https://github.com/chain-of-trust-lab/rest-api";
    public static final PipelineRun RUN = new PipelineRun(
            REPOSITORY_URL,
            ".github/workflows/pipeline.yml",
            "sha256:210ceb8c3a3d9e1fbc7e9ce77bad7dc27ea92bacfe4dc484ff8ae74e14052218",
            "19482736105",
            "1"
    );

    public static final String CREDENTIAL_AT = "/verifiableCredential/0";
    public static final String CUSTODIAN_ROLE_AT = "/verifiableCredential/1";
    public static final String ORGANIZATION_ROLE_AT = "/verifiableCredential/2";
    public static final String REPOSITORY_ROLE_AT = "/verifiableCredential/3";

    private Examples() {}

    public static ObjectNode sourceCommitted() {
        return Data.json("examples/source-committed.json");
    }

    public static ObjectNode imagePublished() {
        return Data.json("examples/image-published.json");
    }

    public static ObjectNode deploymentAuthorized() {
        return Data.json("examples/deployment-authorized.json");
    }

    public static ObjectNode custodianRole() {
        return Data.json("examples/role-custodian.json");
    }

    public static ObjectNode publisherRoleFromOrganization() {
        return Data.json("examples/role-publisher-from-organization.json");
    }

    public static ObjectNode publisherRoleFromRepository() {
        return Data.json("examples/role-publisher-from-repository.json");
    }

    public static ObjectNode presentation(ObjectNode imagePublished) {
        return presentationOf(imagePublished, custodianRole(), publisherRoleFromOrganization(), publisherRoleFromRepository());
    }

    public static ObjectNode presentationOf(ObjectNode... credentials) {
        return obj(
                "@context", arr("https://www.w3.org/2018/credentials/v1"),
                "type", arr("VerifiablePresentation"),
                "verifiableCredential", arr((Object[]) credentials),
                "proof", obj(
                        "type", "Ed25519Signature2018",
                        "verificationMethod", "%s#key-1".formatted(REPOSITORY_AGENT.sov()),
                        "challenge", "c1"
                )
        );
    }

    public static ObjectNode verifiedRecord(ObjectNode presentation, String verified) {
        return obj(
                "pres_ex_id", "p1",
                "state", "done",
                "verified", verified,
                "by_format", obj("pres", obj("dif", presentation))
        );
    }
}
