package me.alex.workflow.utils;

import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import me.alex.workflow.utils.api.CollectionsResponse;
import me.alex.workflow.utils.api.ItemsResponse;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static me.alex.workflow.Main.LOGGER;

public final class HypixelApi {
	public static final String BASE_URL = "https://api.hypixel.net";

	public static <T> @Nullable T getAndParseEndpoint(String endpoint, Codec<T> codec, String name) {
		HttpRequest request = HttpUtils.getRequestBuilder()
			.GET()
			.uri(URI.create(BASE_URL + endpoint))
			.build();

		HttpResponse<InputStream> responseStream;
		try {
			responseStream = HttpUtils.HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());
		} catch (IOException | InterruptedException ex) {
			LOGGER.error("Failed to get {} Data from the Hypixel API!", name, ex);
			return null;
		}

		if (responseStream.statusCode() != 200) {
			LOGGER.error("Failed to get {} Data from the Hypixel API!\nStatus: {}", name, responseStream.statusCode());
		}

		JsonReader reader = new JsonReader(new InputStreamReader(responseStream.body()));
		return codec.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
	}

	public static @Nullable CollectionsResponse getCollections() {
		return getAndParseEndpoint("/v2/resources/skyblock/collections", CollectionsResponse.CODEC, "Collections");
	}

	public static @Nullable ItemsResponse getItems() {
		return getAndParseEndpoint("/v2/resources/skyblock/items", ItemsResponse.CODEC, "Items");
	}
}
