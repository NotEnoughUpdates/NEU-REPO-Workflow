package me.alex.workflow.utils;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.concurrent.Executors;

public final class HttpUtils {
	private static final String USER_AGENT = "NEU-Repo-CI/1.0 (+https://github.com/NotEnoughUpdates/NotEnoughUpdates-REPO)";

	public static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(10))
		.executor(Executors.newVirtualThreadPerTaskExecutor())
		.build();

	public static HttpRequest.Builder getRequestBuilder() {
		HttpRequest.Builder builder = HttpRequest.newBuilder();
		builder.version(HttpClient.Version.HTTP_2);
		builder.header("User-Agent", USER_AGENT);
		return builder;
	}
}
