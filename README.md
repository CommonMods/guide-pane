<img src="common/src/main/resources/assets/guide_pane/icon.png" width="72" align="right" alt="">

# Guide Pane

Read the controls, camera and chat guides in a tabbed desktop viewer for Minecraft players. This prototype tests page rendering and bookmarks before integration with the game.

[日本語](docs/ja.md) · [Português do Brasil](docs/pt-BR.md) · [Deutsch](docs/de.md) · [Español](docs/es.md) · [Français](docs/fr.md) · [简体中文](docs/zh-CN.md) · [한국어](docs/ko.md) · [Русский](docs/ru.md) · [Tiếng Việt](docs/vi.md)

![Guide Pane in use](docs/preview.png)

## Try the reader

Run `./gradlew runReader` with a JDK 17 toolchain and a graphical desktop. Select a guide, switch tabs and choose **Bookmark**. Bookmarks stay in `run/guide-pane/bookmarks.txt`.

Only bundled pages are available. External URLs, scripts, downloads and sign-in are disabled. There is no installable Minecraft JAR at this stage.

## Verify the reader

Run `./gradlew check` for the local navigation and storage tests. On a desktop, `./gradlew verifyReader` exercises the WebView and writes a screenshot to `build/reader/preview.png`. See [the engine evaluation](docs/engine.md) for platform limitations and the work required before web access.

## Feedback and license

[Report a problem](https://github.com/CommonMods/guide-pane/issues) with the game version and steps to reproduce it. [Contributions](https://github.com/CommonMods/.github/blob/main/CONTRIBUTING.md) are welcome.

[MIT](LICENSE) · [CommonMods](https://github.com/CommonMods)

*Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.*
