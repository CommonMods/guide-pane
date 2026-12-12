package org.commonmods.guidepane;

import java.util.List;
import java.util.Optional;

/** Routes are identifiers for packaged pages, never passed to a URL loader. */
enum Guide {
    CONTROLS("controls", List.of(
            new Shortcut("Space", "jump"), new Shortcut("E", "inventory"), new Shortcut("Q", "drop"))),
    CAMERA("camera", List.of(
            new Shortcut("F1", "hud"), new Shortcut("F2", "shot"), new Shortcut("F5", "perspective"))),
    CHAT("chat", List.of(
            new Shortcut("T", "open_chat"), new Shortcut("/", "command"), new Shortcut("Enter", "send")));

    record Shortcut(String key, String action) {}

    final String id;
    final List<Shortcut> shortcuts;

    Guide(String id, List<Shortcut> shortcuts) {
        this.id = id;
        this.shortcuts = shortcuts;
    }

    String route() {
        return "guide://" + id;
    }

    static Optional<Guide> fromRoute(String route) {
        for (Guide guide : values()) if (guide.route().equals(route)) return Optional.of(guide);
        return Optional.empty();
    }
}
