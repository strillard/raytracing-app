package raytracingapp.controller;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;

public class ImageController {

    private Image image;
    private ImageView imageView;

    @FXML
    BorderPane borderPane;

    @FXML
    public void initialize() {
        ImageView imageView = new ImageView(image);

        imageView.setVisible(true);;


       // borderPane.setCenter(imageView);

    }

    public void setImage(Image image) {
        this.image = image;
        ImageView imageView = new ImageView(image);

        imageView.setVisible(true);;


        borderPane.setCenter(imageView);
    }

    public void setImageView(ImageView imageView) {
        this.imageView = imageView;
        imageView.setVisible(true);
        borderPane.setCenter(imageView);
    }
}
