package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.acapy.Did;
import com.github.chainoftrustlab.acapy.admin.AgentAdmin;
import com.github.chainoftrustlab.attestor.core.domain.Role;

public record Actor(Role role, AgentAdmin agent, Did did) {
    public String name() {
        return agent.name();
    }
}
