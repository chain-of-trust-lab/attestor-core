package com.github.chainoftrustlab.attestor.core.config;

import com.github.chainoftrustlab.attestor.core.api.github.GitHubApi;
import com.github.chainoftrustlab.attestor.core.domain.Vocabulary;
import com.github.chainoftrustlab.attestor.core.support.Fail;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record Config(
        Command command,
        String agent,
        String agentsDomain,
        String repository,
        String runId,
        String commit,
        String organization,
        Secret adminKey,
        Secret githubToken,
        String githubApi
) {
    public static final String AGENT = "--agent";
    public static final String AGENTS_DOMAIN = "--agents-domain";
    public static final String REPOSITORY = "--repository";
    public static final String RUN = "--run";
    public static final String COMMIT = "--commit";
    public static final String ORGANIZATION = "--organization";
    public static final String GITHUB_TOKEN = "GH_TOKEN";

    private static final List<String> COMMON = List.of(AGENT, AGENTS_DOMAIN, REPOSITORY, RUN);
    private static final Map<String, Rule> RULES = Map.of(
            AGENT, new Rule("[a-z][a-z0-9-]*(\\.[a-z][a-z0-9-]*)*", "<name>", "an agent name, e.g. maintainer.verified"),
            AGENTS_DOMAIN, new Rule("[A-Za-z0-9.-]+(:[0-9]+)?", "<domain>", "a domain, e.g. goyes.info"),
            REPOSITORY, new Rule("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", "<owner/repo>", "owner/repo, e.g. chain-of-trust-lab/app-verified"),
            RUN, new Rule("[0-9]+", "<run id>", "a workflow run id"),
            COMMIT, new Rule("[0-9a-f]{40}", "<sha>", "a full commit sha"),
            ORGANIZATION, new Rule("did:sov:[1-9A-HJ-NP-Za-km-z]{21,22}", "<did:sov:...>", "a did:sov DID")
    );

    private record Rule(String pattern, String placeholder, String description) {
        void check(String option, String value) {
            if (!Pattern.matches(pattern, value)) throw Fail.ofInvalidOption(option, value, description);
        }
    }

    public static Config read(Command command, String[] args, InputStream stdin, Map<String, String> env) {
        var allowed = Stream
                .concat(COMMON.stream(), Stream.of(command.option()))
                .toList();
        var usage = usage(command, allowed);
        var options = new HashMap<String, String>();
        for (int i = 0; i < args.length; i += 2) {
            if (i + 1 >= args.length || !allowed.contains(args[i])) throw Fail.ofUsage(usage);
            options.put(args[i], args[i + 1]);
        }

        if (options.size() != allowed.size()) throw Fail.ofUsage(usage);

        options.forEach((option, value) -> RULES.get(option).check(option, value));

        var token = env.getOrDefault(GITHUB_TOKEN, "").strip();
        if (token.isEmpty()) throw Fail.ofMissingGitHubToken();

        return new Config(
                command,
                options.get(AGENT),
                options.get(AGENTS_DOMAIN),
                options.get(REPOSITORY),
                options.get(RUN),
                options.getOrDefault(COMMIT, ""),
                options.getOrDefault(ORGANIZATION, ""),
                adminKey(stdin, usage),
                new Secret(token),
                GitHubApi.URL
        );
    }

    private static String usage(Command command, List<String> options) {
        var arguments = options
                .stream()
                .map(option -> "%s %s".formatted(option, RULES.get(option).placeholder()))
                .collect(Collectors.joining(" "));

        return "java -jar %s.jar %s".formatted(command.jar(), arguments);
    }

    private static Secret adminKey(InputStream stdin, String usage) {
        String key;
        try {
            key = new String(stdin.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .findFirst()
                    .orElse("")
                    .strip();
        } catch (IOException _) {
            throw Fail.ofMissingAdminKey(usage);
        }

        if (key.isEmpty()) throw Fail.ofMissingAdminKey(usage);

        return new Secret(key);
    }

    public String repositoryUrl() {
        return "%s/%s".formatted(Vocabulary.GITHUB, repository);
    }
}
