package com.github.chainoftrustlab.attestor.core.domain;

public enum Role {
    AUTHORIZED_MAINTAINER("AuthorizedMaintainer"),
    GATEKEEPER("Gatekeeper"),
    PUBLISHER("Publisher"),
    RELEASE_CUSTODIAN("ReleaseCustodian");

    private final String term;

    Role(String term) {
        this.term = term;
    }

    public String term() {
        return term;
    }
}
