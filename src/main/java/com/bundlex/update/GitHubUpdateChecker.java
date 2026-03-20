package com.bundlex.update;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GitHubUpdateChecker {
    private static final String MOD_ID = "bundlex";
    private static final String GITHUB_OWNER = "YOUR_GITHUB_USERNAME";
    private static final String GITHUB_REPO = "YOUR_REPOSITORY";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static volatile UpdateInfo availableUpdate;

    private GitHubUpdateChecker() {
    }

    public static void startIfNeeded() {
        if (!STARTED.compareAndSet(false, true)) {
            return;
        }

        if (!isRepoConfigured()) {
            return;
        }

        CompletableFuture.runAsync(GitHubUpdateChecker::checkLatestRelease);
    }

    public static Optional<UpdateInfo> getAvailableUpdate() {
        return Optional.ofNullable(availableUpdate);
    }

    private static boolean isRepoConfigured() {
        return !GITHUB_OWNER.equals("YOUR_GITHUB_USERNAME") && !GITHUB_REPO.equals("YOUR_REPOSITORY");
    }

    private static void checkLatestRelease() {
        try {
            String currentVersion = FabricLoader.getInstance()
                    .getModContainer(MOD_ID)
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                    .orElse("0.0.0");

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(REQUEST_TIMEOUT)
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.github.com/repos/" + GITHUB_OWNER + "/" + GITHUB_REPO + "/releases/latest"))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", MOD_ID + "-update-checker")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return;
            }

            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            String latestTag = getString(root, "tag_name", "");
            String latestName = getString(root, "name", latestTag);
            String latestUrl = getString(root, "html_url", "");
            boolean preRelease = root.has("prerelease") && root.get("prerelease").getAsBoolean();

            if (preRelease || latestTag.isEmpty() || latestUrl.isEmpty()) {
                return;
            }

            if (isVersionNewer(currentVersion, latestTag)) {
                availableUpdate = new UpdateInfo(currentVersion, latestTag, latestName, latestUrl);
            }
        } catch (Exception ignored) {
        }
    }

    private static String getString(JsonObject object, String key, String fallback) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return fallback;
        }
        return object.get(key).getAsString();
    }

    private static boolean isVersionNewer(String current, String latest) {
        List<Integer> currentParts = extractNumericVersionParts(current);
        List<Integer> latestParts = extractNumericVersionParts(latest);
        int max = Math.max(currentParts.size(), latestParts.size());
        for (int i = 0; i < max; i++) {
            int c = i < currentParts.size() ? currentParts.get(i) : 0;
            int l = i < latestParts.size() ? latestParts.get(i) : 0;
            if (l > c) {
                return true;
            }
            if (l < c) {
                return false;
            }
        }
        return false;
    }

    private static List<Integer> extractNumericVersionParts(String version) {
        String cleaned = version == null ? "" : version.trim().replaceFirst("^[^0-9]+", "");
        String[] rawParts = cleaned.split("[^0-9]+");
        List<Integer> parts = new ArrayList<>();
        for (String part : rawParts) {
            if (part == null || part.isEmpty()) {
                continue;
            }
            try {
                parts.add(Integer.parseInt(part));
            } catch (NumberFormatException ignored) {
            }
        }
        if (parts.isEmpty()) {
            parts.add(0);
        }
        return parts;
    }
}
