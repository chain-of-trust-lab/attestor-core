package com.github.chainoftrustlab.attestor.core.attest;

import com.github.chainoftrustlab.acapy.Did;

public record Custodian(Did did, String connectionId) {}
