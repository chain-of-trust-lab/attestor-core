package com.github.chainoftrustlab.attestor.core.config;

import com.github.chainoftrustlab.attestor.core.domain.Role;

/// What one attestor issues: its jar, the role its actor needs, and the option it takes besides the common ones.
public enum Command {
    SOURCE_COMMITTED("maintainer-attestor", Role.AUTHORIZED_MAINTAINER, Config.COMMIT),
    DEPLOYMENT_AUTHORIZED("gatekeeper-attestor", Role.GATEKEEPER, Config.ORGANIZATION);

    private final String jar;
    private final Role role;
    private final String option;

    Command(String jar, Role role, String option) {
        this.jar = jar;
        this.role = role;
        this.option = option;
    }

    public String jar() {
        return jar;
    }

    /// the role the actor needs to issue this command's credential
    public Role role() {
        return role;
    }

    public String option() {
        return option;
    }
}
