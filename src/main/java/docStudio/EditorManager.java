package docStudio;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class EditorManager {

    private TabPane tabPane;
    private Map<File, Tab> openTabs = new HashMap<>();
    private Map<File, TextArea> editors = new HashMap<>();
    public EditorManager(TabPane tabPane) {
        this.tabPane = tabPane;
    }

    public void openFile(File file) {
        try {
            // já aberto
            if (openTabs.containsKey(file)) {
                tabPane.getSelectionModel().select(openTabs.get(file));
                return;
            }

            String content = Files.readString(file.toPath());

            TextArea textArea = new TextArea(content);
            Tab tab = new Tab(file.getName(), textArea);
            textArea.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!tab.getText().endsWith("*")) {
                    tab.setText(file.getName() + " *");
                }
            });

            tab.setOnClosed(e -> {
                openTabs.remove(file);
                editors.remove(file);
            });

            openTabs.put(file, tab);
            editors.put(file, textArea);
            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getCurrentContent() {
        Tab tab = tabPane.getSelectionModel().getSelectedItem();
        if (tab == null) return null;

        TextArea area = (TextArea) tab.getContent();
        return area.getText();
    }
    
    public void saveCurrentFile() {
        Tab tab = tabPane.getSelectionModel().getSelectedItem();
        if (tab == null) return;

        File file = getFileFromTab(tab);
        if (file == null) return;

        TextArea editor = (TextArea) tab.getContent();

        try {
            Files.writeString(file.toPath(), editor.getText());

            //remove"*"
            tab.setText(file.getName());

            System.out.println("Arquivo salvo: " + file.getName());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private File getFileFromTab(Tab tab) {
        for (Map.Entry<File, Tab> entry : openTabs.entrySet()) {
            if (entry.getValue() == tab) {
                return entry.getKey();
            }
        }
        return null;
    }
}