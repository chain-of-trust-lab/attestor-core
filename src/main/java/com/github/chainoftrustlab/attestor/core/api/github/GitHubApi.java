package com.github.chainoftrustlab.attestor.core.api.github;

import com.github.chainoftrustlab.acapy.http.Query;
import com.github.chainoftrustlab.acapy.http.RestClient;
import com.github.chainoftrustlab.acapy.support.Json;
import java.time.Duration;
import java.util.Map;

public final class GitHubApi {
    public static final String URL = "https://api.github.com";

    private static final String AUTHORIZATION = "Authorization";
    private static final String ACCEPT = "Accept";
    private static final String API_VERSION = "X-GitHub-Api-Version";
    private static final String JSON = "application/vnd.github+json";
    private static final String RAW = "application/vnd.github.raw";

    private final RestClient rest;

    public GitHubApi(String baseUrl, String token) {
        var headers = Map.of(
                AUTHORIZATION, "Bearer %s".formatted(token),
                ACCEPT, JSON,
                API_VERSION, "2022-11-28"
        );
        this.rest = new RestClient("GitHub", baseUrl, headers, Duration.ofSeconds(30));
    }

    public WorkflowRun run(String repository, String runId) {
        var response = rest.get("/repos/%s/actions/runs/%s".formatted(repository, runId));
        return Json.MAPPER.convertValue(response, WorkflowRun.class);
    }

    public byte[] content(String repository, String path, String ref) {
        var query = Query.of("ref", ref);
        return rest.getBytes("/repos/%s/contents/%s%s".formatted(repository, path, query), RAW);
    }
}
