# Guide Pane reader experiment

Run `./gradlew runReader` from a desktop with JDK 17. The reader opens the Controls page. Open Camera or Chat from Guides, switch between tabs, and use Bookmark to save a page. Closing the last tab is disabled. The reader keeps the bookmark list in `run/guide-pane/bookmarks.txt` and restores it on the next launch.

## What the prototype exercises

The desktop process runs JavaFX WebView 21.0.13, with one WebView shared across all tabs. Returning to a tab rebuilds its short page. Page titles and key descriptions follow the system language. The keys shown are the defaults, so a player's custom bindings may differ.

The only accepted routes are `guide://controls`, `guide://camera`, and `guide://chat`. These are local identifiers. The reader constructs the HTML from bundled text and passes it to [WebEngine.loadContent](https://openjfx.io/javadoc/21/javafx.web/javafx/scene/web/WebEngine.html). It has no address field, credentials, external links or network fetches. It ignores unknown bookmark entries. JavaScript, context menus, pop-ups, drag navigation and cookies are disabled.

Run `./gradlew check` to verify the route list, bookmark storage, escaping and all ten translations. On a desktop, `./gradlew verifyReader` also exercises rendering, tab navigation and bookmark persistence in a separate test directory. The screenshot is saved to `build/reader/preview.png`.

## Limits before an in-game build

WebView renders the built-in pages, but its Java API does not provide a complete security boundary for untrusted web content. Blocking an unexpected page after the navigation event could still let a request reach its destination. Keep arbitrary URLs, user HTML and LAN requests out of this prototype.

An in-game build requires an isolated renderer with a maintained security update path, network policy checked before each request and redirect, and no access to game credentials or user saves. Verify native library licensing and packaging, keyboard focus, GPU sharing, memory usage and background suspension on supported operating systems before distribution. The current process-wide cookie policy must stay outside Minecraft's JVM.
