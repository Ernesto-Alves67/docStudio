package docStudio;

import javafx.scene.control.TreeItem;

import java.io.File;

public class FileService {

    public TreeItem<File> createTree(File rootDir) {
        return createNode(rootDir);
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
}