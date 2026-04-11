package docStudio;

import javafx.application.Application;
import javafx.stage.Stage;

import docStudio.manager.ApplicationManager;
import docStudio.manager.VisualManager;

public class Main extends Application {

    private ApplicationManager app = new ApplicationManager();
    private VisualManager visual = new VisualManager(app);

    @Override
    public void start(Stage stage) {
    	visual.montarTelaPrincipal(stage);

        app.loadLastDirectory();
    }

    @Override
    public void stop() {
        app.stopServePreview();
    }
    
    public static void main(String[] args) {
        launch();
    }
}