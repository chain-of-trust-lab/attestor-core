package com.github.chainoftrustlab.attestor.core.support;

public final class Fail extends RuntimeException {
    private static final String USAGE = """
            usage: %s
            with the agent's admin API key on stdin, and a GitHub token that can read the repository in GH_TOKEN
            """;
    private static final String MISSING_ADMIN_KEY = "expected the agent's admin API key on stdin\n%s";
    private static final String MISSING_GITHUB_TOKEN = "set GH_TOKEN to a GitHub token that can read the repository (gh auth token)";
    private static final String INVALID_OPTION = "%s '%s' is not %s";

    private static final String NO_PUBLIC_DID = "%s has no public DID";
    private static final String NO_REPOSITORY_CONNECTION = """
            %s has no active connection to the repository agent that shows its public DID \
            (run ./create.sh 04.bootstrap in network)""";

    private static final String RUN_OF_ANOTHER_COMMIT = "run %s builds %s, not the commit %s";
    private static final String RUN_FINISHED = "run %s has already finished (%s): it no longer waits for a credential";

    private static final String NOT_CANONICAL = "cannot canonicalize %s: only strings, integers, booleans and null are expected";
    private static final String OFFER_REJECTED = "the repository agent rejected the %s: %s";

    private Fail(String message) {
        super(message);
    }

    public static Fail ofUsage(String usage) {
        return new Fail(USAGE.formatted(usage));
    }

    public static Fail ofMissingAdminKey(String usage) {
        return new Fail(MISSING_ADMIN_KEY.formatted(USAGE.formatted(usage)));
    }

    public static Fail ofMissingGitHubToken() {
        return new Fail(MISSING_GITHUB_TOKEN);
    }

    public static Fail ofInvalidOption(String option, String value, String expected) {
        return new Fail(INVALID_OPTION.formatted(option, value, expected));
    }

    public static Fail ofNoPublicDid(String agent) {
        return new Fail(NO_PUBLIC_DID.formatted(agent));
    }

    public static Fail ofNoRepositoryConnection(String agent) {
        return new Fail(NO_REPOSITORY_CONNECTION.formatted(agent));
    }

    public static Fail ofRunOfAnotherCommit(String run, String headSha, String commit) {
        return new Fail(RUN_OF_ANOTHER_COMMIT.formatted(run, headSha, commit));
    }

    public static Fail ofRunFinished(String run, String conclusion) {
        return new Fail(RUN_FINISHED.formatted(run, conclusion));
    }

    public static Fail ofNotCanonical(String value) {
        return new Fail(NOT_CANONICAL.formatted(value));
    }

    public static Fail ofOfferRejected(String type, String reason) {
        return new Fail(OFFER_REJECTED.formatted(type, reason));
    }
}
