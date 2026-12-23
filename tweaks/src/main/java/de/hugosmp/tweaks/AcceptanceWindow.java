package de.hugosmp.tweaks;

final class AcceptanceWindow {
    private static final long DURATION_MS = 10_000;
    private Runnable action;
    private long deadline;
    private boolean visible;

    AcceptanceWindow(Runnable action) {
        this.action = action;
    }

    void update(long now, long fullyVisibleFor) {
        // Vanilla reports zero during the slide-in. Queued toasts receive no updates.
        if (!visible && fullyVisibleFor > 0) {
            deadline = now - fullyVisibleFor + DURATION_MS;
            visible = true;
        }
        if (visible && now >= deadline) dismiss();
    }

    void accept(long now) {
        if (!visible || finished() || now >= deadline) return;
        Runnable once = action;
        dismiss();
        once.run();
    }

    void dismiss() {
        action = null;
    }

    boolean finished() {
        return action == null;
    }
}
