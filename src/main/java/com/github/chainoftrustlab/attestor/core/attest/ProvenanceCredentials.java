package com.github.chainoftrustlab.attestor.core.attest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.chainoftrustlab.attestor.core.domain.CredentialType;
import com.github.chainoftrustlab.attestor.core.domain.PipelineRun;
import com.github.chainoftrustlab.attestor.core.domain.Vocabulary;
import com.github.chainoftrustlab.attestor.core.support.Jcs;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static com.github.chainoftrustlab.acapy.support.Json.arr;
import static com.github.chainoftrustlab.acapy.support.Json.obj;

/// The provenance credentials people issue, laid out as provenance/v1: the envelope, each subject and the link to the
/// predecessor by its JCS digest.
public enum ProvenanceCredentials {
    INSTANCE;

    /// the run's first credential: the maintainer names the commit the run builds
    public ObjectNode sourceCommitted(Actor issuer, PipelineRun run, String commit, Instant now) {
        var artifact = sourceRevision(run, commit);

        return source(CredentialType.SOURCE_COMMITTED, issuer, run, artifact, now);
    }

    /// the run's only credential: the maintainer refuses the commit the run builds
    public ObjectNode sourceRejected(Actor issuer, PipelineRun run, String commit, String reason, Instant now) {
        var artifact = sourceRevision(run, commit);
        artifact.put("reason", reason);

        return source(CredentialType.SOURCE_REJECTED, issuer, run, artifact, now);
    }

    private static ObjectNode sourceRevision(PipelineRun run, String commit) {
        return obj(
                "id", "urn:git:sha1:%s".formatted(commit),
                "type", "SourceRevision",
                "digest", "sha1:%s".formatted(commit),
                "registry", run.repository(),
                "location", "%s/commit/%s".formatted(run.repository(), commit)
        );
    }

    private static ObjectNode source(CredentialType type, Actor issuer, PipelineRun run, ObjectNode artifact, Instant now) {
        var subject = obj(
                "issuerRoleCredential", type.issuerRole(),
                "name", type.label(),
                "artifact", artifact,
                "pipeline", run.json(type)
        );

        return credential(type, issuer, subject, now);
    }

    /// the authorization to deploy the image that Image published names, linked to that credential
    public ObjectNode deploymentAuthorized(Actor issuer, PipelineRun run, JsonNode imagePublished, Instant now) {
        var type = CredentialType.DEPLOYMENT_AUTHORIZED;
        var published = imagePublished.at("/credentialSubject/artifact");
        var artifact = (ObjectNode) published.deepCopy();
        artifact.put("decision", "Approved");
        artifact.put("environment", "Production");
        var subject = obj(
                "issuerRoleCredential", type.issuerRole(),
                "name", type.label(),
                "artifact", artifact,
                "pipeline", run.json(type),
                "previousCredential", obj(
                        "id", imagePublished.path("id"),
                        "credentialDigest", Jcs.digest(imagePublished)
                )
        );

        return credential(type, issuer, subject, now);
    }

    private static ObjectNode credential(CredentialType type, Actor issuer, ObjectNode subject, Instant now) {
        return obj(
                "@context", arr(Vocabulary.VC_CONTEXT, Vocabulary.PROVENANCE_CONTEXT),
                "id", "urn:uuid:%s".formatted(UUID.randomUUID()),
                "type", arr(Vocabulary.VERIFIABLE_CREDENTIAL, Vocabulary.PROVENANCE_CREDENTIAL, type.term()),
                "issuer", issuer.did().sov(),
                "issuanceDate", now
                        .truncatedTo(ChronoUnit.SECONDS)
                        .toString(),
                "credentialSchema", obj(
                        "id", Vocabulary.PROVENANCE_SCHEMA,
                        "type", Vocabulary.SCHEMA_VALIDATOR
                ),
                "credentialSubject", subject
        );
    }
}
