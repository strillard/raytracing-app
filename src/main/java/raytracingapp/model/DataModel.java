package raytracingapp.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class DataModel {

    private SQLite sqLite = new SQLite();

    private final StringProperty imageName = new SimpleStringProperty("Image");
    private final StringProperty path = new SimpleStringProperty("chemin/vers/scene");
    private final StringProperty processingName = new SimpleStringProperty("Traitement");

    private final IntegerProperty startDepth = new SimpleIntegerProperty(1);
    private final IntegerProperty endDepth = new SimpleIntegerProperty(20);
    private final IntegerProperty resX = new SimpleIntegerProperty(1920);
    private final IntegerProperty resY = new SimpleIntegerProperty(1080);

    public SQLite getSqLite() {
        return sqLite;
    }

    public StringProperty imageNameProperty() {
        return imageName;
    }

    public final String getImageName() {
        return imageNameProperty().get();
    }

    public final void setImageName(String imageName) {
        imageNameProperty().set(imageName);
    }

    public StringProperty pathProperty() {
        return path;
    }

    public final String getPath() {
        return pathProperty().get();
    }

    public final void setPath(String path) {
        pathProperty().set(path);
    }

    public StringProperty processingNameProperty() {
        return processingName;
    }

    public final String getProcessingName() {
        return processingNameProperty().get();
    }

    public final void setProcessingName(String name) {
        processingNameProperty().set(name);
    }

    public IntegerProperty startDepthProperty() {
        return startDepth;
    }

    public final int getStartDepth() {
        return startDepthProperty().get();
    }

    public final void setStartDepth(int startDepth) {
        startDepthProperty().set(startDepth);
    }

    public IntegerProperty endDepthProperty() {
        return endDepth;
    }

    public final int getEndDepth() {
        return endDepthProperty().get();
    }

    public final void setEndDepth(int endDepth) {
        endDepthProperty().set(endDepth);
    }

    public IntegerProperty resXProperty() {
        return resX;
    }

    public final int getResX() {
        return resXProperty().get();
    }

    public final void setResX(int resX) {
        resXProperty().set(resX);
    }

    public IntegerProperty resYProperty() {
        return resY;
    }

    public final int getResY() {
        return resYProperty().get();
    }

    public final void setResY(int resY) {
        resYProperty().set(resY);
    }

}
