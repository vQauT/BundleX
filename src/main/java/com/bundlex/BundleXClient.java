package com.bundlex;

import net.fabricmc.api.ClientModInitializer;
import com.bundlex.update.GitHubUpdateChecker;

public class BundleXClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GitHubUpdateChecker.startIfNeeded();
    }
}
