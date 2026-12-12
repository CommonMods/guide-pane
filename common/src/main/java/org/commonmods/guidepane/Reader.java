package org.commonmods.guidepane;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.nio.file.Path;
import java.util.Locale;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToolBar;
import javafx.scene.input.DragEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public final class Reader extends Application {
    private Pages pages;
    private Bookmarks saved;
    private MenuButton bookmarks;
    private Guide current;
    TabPane tabs;
    WebView view;
    Button bookmark;

    public static void main(String[] args) {
        // This is a separate process. Never replace the game's global cookie handler.
        CookieHandler.setDefault(new CookieManager(null, CookiePolicy.ACCEPT_NONE));
        launch(args);
    }

    @Override public void start(Stage stage) throws IOException {
        stage.setTitle("Guide Pane");
        stage.setMinWidth(480);
        stage.setMinHeight(340);
        stage.setScene(scene(Path.of("run", "guide-pane"), Locale.getDefault()));
        stage.show();
    }

    Scene scene(Path directory, Locale locale) throws IOException {
        view = new WebView();
        tabs = new TabPane();
        bookmark = new Button();
        pages = new Pages(locale);
        saved = new Bookmarks(directory);

        var engine = view.getEngine();
        engine.setJavaScriptEnabled(false);
        engine.setCreatePopupHandler(features -> null);
        view.setContextMenuEnabled(false);
        view.addEventFilter(DragEvent.ANY, DragEvent::consume);

        var guides = new MenuButton(pages.label("guides"));
        for (Guide guide : Guide.values()) guides.getItems().add(item(guide));
        bookmarks = new MenuButton(pages.label("bookmarks"));
        bookmark.setOnAction(event -> {
            try {
                saved.toggle(current);
                refreshBookmarks();
            } catch (IOException failure) {
                var alert = new Alert(Alert.AlertType.ERROR, pages.label("write_error"));
                alert.initOwner(bookmark.getScene().getWindow());
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        });

        var space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        var toolbar = new ToolBar(guides, bookmarks, space, bookmark);
        tabs.getSelectionModel().selectedItemProperty().addListener((property, previous, next) -> {
            if (previous != null) previous.setContent(null);
            if (next == null) return;
            current = (Guide) next.getUserData();
            next.setContent(view);
            view.setAccessibleText(pages.label(current.id));
            engine.loadContent(pages.render(current));
            refreshBookmarks();
        });
        open(Guide.CONTROLS);
        var root = new BorderPane(tabs, toolbar, null, null, null);
        root.setStyle("-fx-base: #2d3938; -fx-background: #172020; -fx-accent: #38775c;"
                + "-fx-focus-color: #92d5b0; -fx-font-size: 14px;");
        return new Scene(root, 700, 455);
    }

    private MenuItem item(Guide guide) {
        var menu = new MenuItem(pages.label(guide.id));
        menu.setOnAction(event -> open(guide));
        return menu;
    }

    void open(Guide guide) {
        for (Tab tab : tabs.getTabs()) {
            if (tab.getUserData() == guide) {
                tabs.getSelectionModel().select(tab);
                return;
            }
        }
        var tab = new Tab(pages.label(guide.id));
        tab.setUserData(guide);
        tab.setOnClosed(event -> updateCloseButtons());
        tabs.getTabs().add(tab);
        updateCloseButtons();
        tabs.getSelectionModel().select(tab);
    }

    private void updateCloseButtons() {
        tabs.getTabs().forEach(tab -> tab.setClosable(tabs.getTabs().size() > 1));
    }

    private void refreshBookmarks() {
        bookmarks.getItems().clear();
        for (Guide guide : saved.entries()) bookmarks.getItems().add(item(guide));
        bookmarks.setDisable(saved.entries().isEmpty());
        bookmark.setText(pages.label(saved.entries().contains(current) ? "remove" : "save"));
    }
}
