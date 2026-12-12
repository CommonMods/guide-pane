package org.commonmods.guidepane;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ReaderTest {
    @Test void onlyExactInternalRoutesAreAccepted() {
        for (var guide : Guide.values()) assertEquals(guide, Guide.fromRoute(guide.route()).orElseThrow());
        for (String address : List.of("https://example.org/", "guide://chat/..", "guide://user@chat",
                "guide://controls?url=http://127.0.0.1", "file:///local", "guide://CHAT", "data:text/html,hello")) {
            assertTrue(Guide.fromRoute(address).isEmpty());
        }
    }

    @Test void bookmarksRoundTripAndIgnoreUnknownData(@TempDir Path dir) throws IOException {
        var file = dir.resolve("bookmarks.txt");
        Files.write(file, List.of("guide://chat", "https://example.org", "guide://chat"));
        var marks = new Bookmarks(dir);
        assertEquals(Set.of(Guide.CHAT), marks.entries());
        marks.toggle(Guide.CONTROLS);
        marks.toggle(Guide.CHAT);
        assertEquals(Set.of(Guide.CONTROLS), new Bookmarks(dir).entries());
        assertEquals(List.of("guide://controls"), Files.readAllLines(file));
    }

    @Test void rejectsOversizedStorage(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("bookmarks.txt"), "x".repeat(4097));
        assertThrows(IOException.class, () -> new Bookmarks(dir));
    }

    @Test void rendersEveryGuideInEveryLocaleWithoutExternalReferences() throws IOException {
        for (String language : List.of("de", "en", "es", "fr", "ja", "ko", "pt", "ru", "vi", "zh")) {
            var pages = new Pages(Locale.forLanguageTag(language));
            for (var guide : Guide.values()) {
                String page = pages.render(guide);
                assertTrue(page.contains(pages.label(guide.id)));
                assertTrue(page.contains("default-src 'none'"));
                assertFalse(page.contains("href="));
                assertFalse(page.contains("src="));
                assertFalse(page.contains("<script"));
                assertEquals(guide.shortcuts.size(), page.split("<kbd>").length - 1);
            }
            for (String key : List.of("guides", "bookmarks", "save", "remove", "write_error")) {
                assertFalse(pages.label(key).isBlank());
            }
        }
    }

    @Test void escapesLocalizedText() {
        assertEquals("&lt;img&gt;&amp;", Pages.escape("<img>&"));
    }
}
