package com.bundlex;

public final class UpdateAlertState {
    private static boolean shownThisSession = false;

    private UpdateAlertState() {
    }

    public static boolean shouldShowOnTitle() {
        return !shownThisSession;
    }

    public static void markShown() {
        shownThisSession = true;
    }
}
