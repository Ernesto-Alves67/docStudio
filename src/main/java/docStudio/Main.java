
package docStudio;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;

public class Main extends Application {

    private TextArea logArea = new TextArea();
    private WebView webView = new WebView();
    private TextArea editor = new TextArea();

    private TreeView<File> fileTree = new TreeView<>();

    private File selectedDir;
    private File currentFile;

    @Override
    public void start(Stage stage) {

        // 🔝 Toolbar
        Button btnSelect = new Button("📂 Abrir Projeto");
        Button btnBuild = new Button("⚙️ Build");

        btnSelect.setOnAction(e -> selectDirectory(stage));
        btnBuild.setOnAction(e -> generateDocs());

        ToolBar toolBar = new ToolBar(btnSelect, btnBuild);

        // 🌳 Tree de arquivos
        fileTree.setPrefWidth(250);
        fileTree.setOnMouseClicked(e -> openSelectedFile());
        fileTree.setCellFactory(tv -> new TreeCell<>() {
            @Override
            protected void updateItem(File file, boolean empty) {
                super.updateItem(file, empty);

                if (empty || file == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(file.getName().isEmpty() ? file.getAbsolutePath() : file.getName());

                    Label icon = new Label();

                    if (file.isDirectory()) {
                        icon.setText("📁");
                    } else if (file.getName().endsWith(".md")) {
                        icon.setText("📄");
                    } else {
                        icon.setText("📃");
                    }

                    setGraphic(icon);
                }
            }
        });
        // 📝 Editor + Preview
        TabPane editorTabs = new TabPane();

        Tab tabEditor = new Tab("Editor", editor);
        Tab tabPreview = new Tab("Preview", webView);

        editorTabs.getTabs().addAll(tabEditor, tabPreview);
        editorTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // 📐 Split principal (esquerda/direita)
        SplitPane horizontalSplit = new SplitPane();
        horizontalSplit.setOrientation(Orientation.HORIZONTAL);
        horizontalSplit.getItems().addAll(fileTree, editorTabs);
        horizontalSplit.setDividerPositions(0.25);

        // 🖥️ Console
        logArea.setPrefHeight(120);

        SplitPane verticalSplit = new SplitPane();
        verticalSplit.setOrientation(Orientation.VERTICAL);
        verticalSplit.getItems().addAll(horizontalSplit, logArea);
        verticalSplit.setDividerPositions(0.8);

        BorderPane root = new BorderPane();
        root.setTop(toolBar);
        root.setCenter(verticalSplit);

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/docStudio/style.css").toExternalForm());
        stage.setTitle("DocStudio");
        stage.setScene(scene);
        stage.show();
    }

    // 📂 Selecionar pasta
    private void selectDirectory(Stage stage) {
        DirectoryChooser chooser = new DirectoryChooser();
        File dir = chooser.showDialog(stage);

        if (dir != null) {
            selectedDir = dir;
            log("Projeto aberto: " + dir.getAbsolutePath());
            loadFileTree(dir);
        }
    }

    // 🌳 Montar árvore
    private void loadFileTree(File rootDir) {
        TreeItem<File> rootItem = createNode(rootDir);
        fileTree.setRoot(rootItem);
        fileTree.setShowRoot(true);
    }

    private TreeItem<File> createNode(File file) {
        TreeItem<File> item = new TreeItem<>(file);

        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    item.getChildren().add(createNode(child));
                }
            }
        }

        return item;
    }

    // 📄 Abrir arquivo no editor
    private void openSelectedFile() {
        TreeItem<File> item = fileTree.getSelectionModel().getSelectedItem();
        if (item == null) return;

        File file = item.getValue();

        if (file.isFile()) {
            try {
                currentFile = file;
                String content = Files.readString(file.toPath());
                editor.setText(content);
                log("Arquivo aberto: " + file.getName());
            } catch (Exception e) {
                log("Erro ao abrir arquivo");
            }
        }
    }

    // ⚙️ Gerar docs
    private void generateDocs() {
        if (selectedDir == null) {
            log("Selecione um projeto primeiro!");
            return;
        }

        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder("mkdocs", "build");
                pb.directory(selectedDir);
                pb.environment().put("PYTHONUTF8", "1");
                pb.environment().put("PYTHONIOENCODING", "utf-8");
                pb.environment().put("NO_COLOR", "1");
                pb.redirectErrorStream(true);
                pb.redirectErrorStream(true);

                log("Gerando documentação...");

                Process process = pb.start();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream())
                );

                String line;
                while ((line = reader.readLine()) != null) {
                    log(line);
                }

                int exitCode = process.waitFor();

                if (exitCode == 0) {
                    log("Build concluído!");
                    loadPreview();
                } else {
                    log("Erro no build!");
                }

            } catch (Exception e) {
                log("Erro: " + e.getMessage());
            }
        }).start();
    }

    // 🌐 Preview
    private void loadPreview() {
        File index = new File(selectedDir, "site/index.html");

        if (!index.exists()) {
            log("index.html não encontrado!");
            return;
        }

        Platform.runLater(() ->
                webView.getEngine().load(index.toURI().toString())
        );
    }

    // 🖥️ Log
    private void log(String msg) {
        Platform.runLater(() ->
                logArea.appendText(msg + "\n")
        );
    }

    public static void main(String[] args) {
        launch();
    }
}