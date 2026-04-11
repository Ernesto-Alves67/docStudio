package docStudio.manager;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import javafx.application.Platform;

import docStudio.BuildService;
import docStudio.EditorManager;
import docStudio.FileService;
import docStudio.PreviewEngine;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.web.WebView;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class ApplicationManager {
    private File selectedDir;
    private File currentFile;
    private TreeView<File> fileTree = new TreeView<>();
	private FileService fileService = new FileService();
	private BuildService buildService = new BuildService();
	private EditorManager editorManager;
    private WebView webView = new WebView();
	private PreviewEngine previewEngine = new PreviewEngine(webView, selectedDir);
	private CallbackApp callback;
    
	public interface CallbackApp {
		public void callbackUrl(String url);
		public void callbackLog(String msg);
	}
	
	public ApplicationManager() {}
	
	public void setCallback(CallbackApp callbk) {
		this.callback = callbk;
	}
    public void selectDirectory(Stage stage) {
        DirectoryChooser chooser = new DirectoryChooser();
        File dir = chooser.showDialog(stage);
        System.out.println(dir.getAbsolutePath());
        if (dir != null) {
            selectedDir = dir;
            saveLastDirectory(dir);
            log("Projeto aberto: " + dir.getAbsolutePath());
            loadFileTree(dir);
        }
    }

    // 🌳 Montar árvore
    private void loadFileTree(File rootDir) {
    	fileTree.setRoot(fileService.createTree(rootDir));
        fileTree.setShowRoot(true);
        callLoadPreview();
    }

    private void saveLastDirectory(File dir) {
        try (FileWriter writer = new FileWriter(".last_project")) {
            writer.write(dir.getAbsolutePath());
        } catch (IOException e) {
            log("Erro ao salvar último projeto");
        }
    }
    
    public void loadLastDirectory() {
        File file = new File(".last_project");

        if (!file.exists()) return;

        try {
            String path = Files.readString(file.toPath());
            File dir = new File(path);
            if (dir.exists() && dir.isDirectory()) {
                selectedDir = dir;
                log("Carregando último projeto: " + path);
                previewEngine.setSitePath(path);
                loadFileTree(dir);
            }
        } catch (Exception e) {
            log("Erro ao carregar último projeto");
        }
    }

    // 📄 Abrir arquivo no editor
    private void openSelectedFile() {
        TreeItem<File> item = fileTree.getSelectionModel().getSelectedItem();
        if (item == null) return;

        if (item != null && item.getValue().isFile()) {
                currentFile = item.getValue();
                editorManager.openFile(item.getValue());
                log("Arquivo aberto: " + item.getValue().getName());
        }
    }


    public void generateDocs() {
        if (selectedDir == null) {
            log("Selecione um projeto primeiro!");
            return;
        }

        log("Gerando documentação...");

        buildService.build(
                selectedDir,
                this::log,
                this::callLoadPreview
        );
    }
    private void callLoadPreview() {
    	previewEngine.loadPreview(this::log);
    }
    
    public void stopServePreview() {
    	buildService.parar(this::log);
    }
    
    public void configFileTree() {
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
    }
    
    public void runDocs() {
    	if (selectedDir == null) {
    		log("Selecione um projeto primeiro!");
    		return;
    	}
    	
    	log("Subindo servidor da documentação...");
    	
    	buildService.serve(
    			selectedDir,
    			this::log
    			);
    	previewEngine.loadHotPreview();
    	callback.callbackUrl(previewEngine.SERVE_DOC_URL);
    	previewEngine.reloadUrl();
    }
    
    public void setEditorManager(TabPane editors) {
    	editorManager = new EditorManager(editors);
    }
    
    
    public void setLogContainer() {
    	
    }
    
    public void reloadPreview() {
    	previewEngine.reloadUrl();
    }
    
    public void saveFile() {
    	editorManager.saveCurrentFile();
    }

    public File getSelectedDir() 
    {
    	return this.selectedDir;
    }
    
    public TreeView<File> getFileTree(){
    	return this.fileTree;
    }
    
    public WebView getWebView() {
    	return this.webView;
    }
    
    private void log(String msg) {
        Platform.runLater(() ->
                callback.callbackLog(msg + "\n")
        );
    }
}
