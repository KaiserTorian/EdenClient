package at.haha007.edenclient.callbacks;

import net.minecraft.client.input.KeyEvent;

public interface WorldKeyCallback {
    Event<WorldKeyCallback> EVENT = new Event<>(
            listeners -> event -> {
                for (WorldKeyCallback listener : listeners) {
                    if (listener.onKey(event)) {
                        return true;
                    }
                }
                return false;
            });

    /**
     * Called when a key is pressed while the player is in the world and no screen is open.
     * Key repeats and key releases are not reported.
     *
     * @param event The key event
     * @return true if the key event was consumed and should not be processed further
     */
    boolean onKey(KeyEvent event);
}
