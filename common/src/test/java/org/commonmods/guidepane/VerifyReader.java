package org.commonmods.guidepane;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.image.PixelFormat;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Local desktop check, kept separate from the headless test suite. */
public final class VerifyReader {
    private final CompletableFuture<Void> result = new CompletableFuture<>();
    private final Reader reader = new Reader();
    private final Path output = Path.of("build", "reader");
    private Scene scene;
    private int step;

    public static void main(String[] args) throws Exception {
        var check = new VerifyReader();
        Platform.startup(check::start);
        try {
            check.result.get(30, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }

    private void start() {
        try {
            Files.createDirectories(output);
            var directory = Files.createTempDirectory(output, "check-");
            var window = new Stage();
            scene = reader.scene(directory, Locale.ENGLISH);
            window.setScene(scene);
            window.setOpacity(0);
            window.show();
            var engine = reader.view.getEngine();
            if (engine.isJavaScriptEnabled()) throw new AssertionError("JavaScript is active");
            engine.getLoadWorker().stateProperty().addListener((property, before, state) -> {
                if (state == Worker.State.SUCCEEDED) ready(directory);
                if (state == Worker.State.FAILED) result.completeExceptionally(engine.getLoadWorker().getException());
            });
            if (engine.getLoadWorker().getState() == Worker.State.SUCCEEDED) ready(directory);
        } catch (Throwable error) {
            result.completeExceptionally(error);
        }
    }

    private void ready(Path directory) {
        var delay = new PauseTransition(Duration.millis(400));
        delay.setOnFinished(event -> {
            try {
                Guide expected = step == 1 ? Guide.CAMERA : Guide.CONTROLS;
                var document = reader.view.getEngine().getDocument();
                String heading = document.getElementsByTagName("h1").item(0).getTextContent().trim();
                if (!heading.equalsIgnoreCase(expected.id) || document.getElementsByTagName("kbd").getLength() != 3) {
                    throw new AssertionError("Unexpected document for " + expected);
                }
                if (step == 0) {
                    step++;
                    reader.open(Guide.CAMERA);
                } else if (step == 1) {
                    reader.bookmark.fire();
                    if (!new Bookmarks(directory).entries().contains(Guide.CAMERA)) {
                        throw new AssertionError("Bookmark not saved");
                    }
                    screenshot();
                    step++;
                    reader.open(Guide.CONTROLS);
                } else {
                    if (reader.tabs.getTabs().size() != 2) throw new AssertionError("Duplicate tab");
                    result.complete(null);
                }
            } catch (Throwable error) {
                result.completeExceptionally(error);
            }
        });
        delay.play();
    }

    private void screenshot() throws Exception {
        var snapshot = scene.snapshot(null);
        int width = (int) snapshot.getWidth();
        int height = (int) snapshot.getHeight();
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[width * height];
        snapshot.getPixelReader().getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
        image.setRGB(0, 0, width, height, pixels, 0, width);
        ImageIO.write(image, "png", output.resolve("preview.png").toFile());
    }
}
