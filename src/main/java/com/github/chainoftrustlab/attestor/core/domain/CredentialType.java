package com.github.chainoftrustlab.attestor.core.domain;

import com.fasterxml.jackson.databind.node.ObjectNode;

import static com.github.chainoftrustlab.acapy.support.Json.obj;

public enum CredentialType {
    SOURCE_COMMITTED("SourceCommitted", "Source committed", "attest_commit_maintainer", "Attest commit by maintainer",
            "Human", Role.AUTHORIZED_MAINTAINER, "Authorized Maintainer"),
    SOURCE_REJECTED("SourceRejected", "Source rejected", "attest_commit_maintainer", "Attest commit by maintainer",
            "Human", Role.AUTHORIZED_MAINTAINER, "Authorized Maintainer"),
    IMAGE_PUBLISHED("ImagePublished", "Image published", "publish_image", "Publish image",
            "Service", Role.PUBLISHER, "Publisher"),
    DEPLOYMENT_AUTHORIZED("DeploymentAuthorized", "Deployment authorized", "authorize_deployment_gatekeeper", "Authorize deployment by gatekeeper",
            "Human", Role.GATEKEEPER, "Gatekeeper");

    private final String term;
    private final String label;
    private final String jobId;
    private final String jobName;
    private final String issuerKind;
    private final Role role;
    private final String roleTitle;

    CredentialType(String term, String label, String jobId, String jobName, String issuerKind, Role role, String roleTitle) {
        this.term = term;
        this.label = label;
        this.jobId = jobId;
        this.jobName = jobName;
        this.issuerKind = issuerKind;
        this.role = role;
        this.roleTitle = roleTitle;
    }

    public String term() {
        return term;
    }

    /// the step in words, the credential's name
    public String label() {
        return label;
    }

    /// the id of the pipeline job that runs this step
    public String jobId() {
        return jobId;
    }

    public String jobName() {
        return jobName;
    }

    public Role role() {
        return role;
    }

    /// who issues it: the kind of issuer, its role and a title for people
    public ObjectNode issuerRole() {
        return obj(
                "type", issuerKind,
                "role", role.term(),
                "title", "%s - %s".formatted(issuerKind, roleTitle)
        );
    }

    public String schemaUri() {
        return "%s%s".formatted(Vocabulary.PROVENANCE_TYPE_PREFIX, term);
    }
}
