package com.bundlex.update;

public record UpdateInfo(
        String currentVersion,
        String latestVersion,
        String releaseName,
        String releaseUrl
) {
}
