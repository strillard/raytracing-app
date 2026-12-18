//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package raytracingapp;

import raytracingapp.controller.MainController;
import raytracingapp.model.DataModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class RayTracingApplication extends Application {

    public RayTracingApplication() {
    }

    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/raytracingapp/View/main_window.fxml"));
        Parent root = (Parent)loader.load();
        MainController controller = loader.getController();

        DataModel dataModel = new DataModel();
        controller.setDataModel(dataModel);


        Scene scene = new Scene(root);
        stage.setTitle("Raytracing");
        stage.setScene(scene);
        stage.setWidth(1200);
        stage.setHeight(720);
        stage.resizableProperty().setValue(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(new String[0]);

    }
}


