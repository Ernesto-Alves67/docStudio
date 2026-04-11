package docStudio.manager;

import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.stage.Stage;

public class VisualManager  implements ApplicationManager.CallbackApp {
	
    private TextArea logArea = new TextArea();
    private ApplicationManager app;
    private TextField txtUrl = new TextField("http://");
    private Scene scene;
	
    public VisualManager(ApplicationManager appM) {
    	appM.setCallback(this);
    	 this.app = appM;
    }
    
	public void montarTelaPrincipal(Stage stage) {
		
    	WebEngine engine = app.getWebView().getEngine();
        // 🔝 Toolbar
        Button btnSelect = new Button("📂 Abrir Projeto");
        Button btnBuild = new Button("⚙️ Build");
        Button btnServe = new Button("⚙️ Run");
        Button btnStop = new Button("⚙️ Stop");

        btnSelect.setOnAction(e -> app.selectDirectory(stage));
        btnBuild.setOnAction(e -> app.generateDocs());
        btnServe.setOnAction(e -> app.runDocs());
        btnStop.setOnAction(e -> app.stopServePreview());

        ToolBar toolBar = new ToolBar(btnSelect, btnBuild, btnServe, btnStop);


        // 📝 Editor com múltiplas abas
        TabPane editorTabs = new TabPane();
        app.setEditorManager(editorTabs);
    	// Botão para ir até a URL digitada
    	Button btnGo = new Button("Ir");
    	Button btnReload = new Button("🔄");
    	btnGo.setOnAction(e -> engine.load(txtUrl.getText()));
    	btnReload.setOnAction(e -> app.reloadPreview());
    	// Carregar ao apertar "Enter" no TextField
    	txtUrl.setOnAction(e -> engine.load(txtUrl.getText()));

    	// Layout da barra de endereços
    	HBox addressBar = new HBox(5, txtUrl, btnGo, btnReload);
    	HBox.setHgrow(txtUrl, Priority.ALWAYS);
    	// Layout principal da Aba
    	VBox previewContainer = new VBox(5, addressBar, app.getWebView());
    	VBox.setVgrow(app.getWebView(), Priority.ALWAYS);
    	
    	Tab tabPreview = new Tab("Preview", previewContainer);
    	editorTabs.getTabs().add(tabPreview);
    	editorTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    	app.configFileTree();
        SplitPane horizontalSplit = new SplitPane();
        horizontalSplit.setOrientation(Orientation.HORIZONTAL);
        horizontalSplit.getItems().addAll(app.getFileTree(), editorTabs);
        horizontalSplit.setDividerPositions(0.25);

        // Console
        logArea.setPrefHeight(120);

        SplitPane verticalSplit = new SplitPane();
        verticalSplit.setOrientation(Orientation.VERTICAL);
        verticalSplit.getItems().addAll(horizontalSplit, logArea);
        verticalSplit.setDividerPositions(0.8);

        BorderPane root = new BorderPane();
        root.setTop(toolBar);
        root.setCenter(verticalSplit);

        scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/docStudio/style.css").toExternalForm());
        stage.setTitle("DocStudio");
        stage.setScene(scene);
        stage.show();
        
        scene.setOnKeyPressed(event -> {
            if (event.isControlDown() && event.getCode().toString().equals("S")) {
                app.saveFile();
                app.runDocs();
            }
        });
	}
	
    @Override
    public void callbackUrl(String url) {
    	txtUrl.setText(url);
    }
    
    @Override
    public void callbackLog(String msg) {
    	logArea.setText(msg);
    	System.err.println(msg);
    }
}
