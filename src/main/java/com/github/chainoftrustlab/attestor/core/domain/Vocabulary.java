package com.github.chainoftrustlab.attestor.core.domain;

public final class Vocabulary {
    public static final String CONTEXTS = "https://chain-of-trust-lab.github.io/contexts";
    public static final String VC_CONTEXT = "https://www.w3.org/2018/credentials/v1";
    public static final String PROVENANCE_CONTEXT = "%s/provenance/v1.jsonld".formatted(CONTEXTS);
    public static final String PROVENANCE_SCHEMA = "%s/provenance/v1.schema.json".formatted(CONTEXTS);
    public static final String SCHEMA_VALIDATOR = "JsonSchemaValidator2018";
    public static final String VERIFIABLE_CREDENTIAL = "VerifiableCredential";
    public static final String PROVENANCE_CREDENTIAL = "ProvenanceCredential";
    public static final String ROLE_CREDENTIAL = "RoleCredential";
    /// what an input descriptor asks for: the expanded type, as ACA-Py matches it
    public static final String PROVENANCE_TYPE_PREFIX = "%s/provenance/v1#".formatted(CONTEXTS);
    public static final String ROLE_TYPE = "%s/role/v1#%s".formatted(CONTEXTS, ROLE_CREDENTIAL);
    /// the only proof type ACA-Py signs with a did:sov key
    public static final String PROOF_TYPE = "Ed25519Signature2018";
    public static final String GITHUB = "https://github.com";

    private Vocabulary() {}
}
