package com.github.chainoftrustlab.attestor.core.domain;

public enum CredentialType {
    SOURCE_COMMITTED("SourceCommittedCredential", "commit", Role.AUTHORIZED_MAINTAINER),
    IMAGE_PUBLISHED("ImagePublishedCredential", "publish-image", Role.PUBLISHER),
    IMAGE_APPROVED("ImageApprovedCredential", "approve", Role.GATEKEEPER);

    private final String term;
    private final String step;
    private final Role role;

    CredentialType(String term, String step, Role role) {
        this.term = term;
        this.step = step;
        this.role = role;
    }

    public String term() {
        return term;
    }

    public String step() {
        return step;
    }

    public Role role() {
        return role;
    }

    public String schemaUri() {
        return "%s%s".formatted(Vocabulary.PROVENANCE_TYPE_PREFIX, term);
    }
}
