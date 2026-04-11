package docStudio;

import java.io.File;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.scene.web.WebView;

public class PreviewEngine {

	private WebView webViewPreview;
	private File selectedDir;
	public final String SERVE_DOC_URL = "http://127.0.0.1:8000/";
	public final String INDEX_PATH = "\\"+"site"+"\\"+"index.html";
	public String siteFullPath = "";
	public PreviewEngine(WebView view, File selcDir) {
		this.webViewPreview = view;
		this.selectedDir = selcDir;
	}
	
    public void loadPreview(Consumer<String> logCallback) {
//        File index = new File(selectedDir, INDEX_PATH);
        File index = new File(siteFullPath); // TODO: Melhorar

		System.out.println("index path " + siteFullPath);
	
        if (!index.exists()) {
        	logCallback.accept("index.html não encontrado!");
            return;
        }

        Platform.runLater(() ->
        webViewPreview.getEngine().load(index.toURI().toString())
        );
    }

    public void loadHotPreview() {
        
    	Platform.runLater(() ->
        webViewPreview.getEngine().load(SERVE_DOC_URL));
    
    }
    
    public void reloadUrl() {
    	Platform.runLater(() ->
        webViewPreview.getEngine().reload());
    }
    
    public void setSitePath(String path) {
    	this.siteFullPath = path+INDEX_PATH;
    }
}
