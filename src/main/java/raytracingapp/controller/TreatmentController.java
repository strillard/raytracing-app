package raytracingapp.controller;

import raytracingapp.model.DataModel;
import raytracingapp.model.Traitement;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public class TreatmentController {

    @FXML
    TableView<Traitement> tableTraitement;
    @FXML
    TableColumn<Traitement, String> nomImageCol;
    @FXML
    TableColumn<Traitement, Integer> tempsExecutionCol;
    @FXML
    TableColumn<Traitement, Integer> nbRayonsCol;
    @FXML
    TableColumn<Traitement, ImageView> imageCol;
    @FXML
    TableColumn<Traitement, Integer> resXCol;
    @FXML
    TableColumn<Traitement, Integer> resYCol;
    @FXML
    TableColumn<Traitement, Integer> profondeurCol;

    private DataModel dataModel;

    private String traitement;

    @FXML
    public void initialize() {
        nomImageCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNomImage()));
        tempsExecutionCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getTpsExecution()).asObject());
        nbRayonsCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNbRayons()).asObject());
        resXCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getX()).asObject());
        resYCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getY()).asObject());
        profondeurCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getProfondeur()).asObject());
        imageCol.setCellValueFactory(cellData -> new SimpleObjectProperty<>(new ImageView(cellData.getValue().getImage())));


        nomImageCol.setCellFactory(column -> {
            return new TableCell<Traitement, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item);
                        setAlignment(Pos.CENTER);
                    }
                }
            };
        });

        tempsExecutionCol.setCellFactory(column -> {
            return new TableCell<Traitement, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item.toString());
                        setAlignment(Pos.CENTER);
                    }
                }
            };
        });

        nbRayonsCol.setCellFactory(column -> {
            return new TableCell<Traitement, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item.toString());
                        setAlignment(Pos.CENTER);
                    }
                }
            };
        });

        imageCol.setCellFactory(column -> {
            return new TableCell<Traitement, ImageView>() {
                @Override
                protected void updateItem(ImageView item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        HBox box = new HBox(item);
                        box.setAlignment(Pos.CENTER);
                        setGraphic(box);
                    }
                }
            };
        });

        resXCol.setCellFactory(column -> {
            return new TableCell<Traitement, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item.toString());
                        setAlignment(Pos.CENTER);
                    }
                }
            };
        });

        resYCol.setCellFactory(column -> {
            return new TableCell<Traitement, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item.toString());
                        setAlignment(Pos.CENTER);
                    }
                }
            };
        });

        profondeurCol.setCellFactory(column -> {
            return new TableCell<Traitement, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item.toString());
                        setAlignment(Pos.CENTER);
                    }
                }
            };
        });

    }

    @FXML
    public void onTableClicked() {
        // verif si on clique sur une image
        if (tableTraitement.getSelectionModel().getSelectedCells().isEmpty()) {return;}

        if (tableTraitement.getSelectionModel().getSelectedCells().getFirst().getColumn() == 0) {

            String nomImage = tableTraitement.getSelectionModel().getSelectedItem().getNomImage();

            int imageId = dataModel.getSqLite().getImageId(traitement, nomImage);
            int resX = dataModel.getSqLite().getResXFromImage(imageId);
            int resY = dataModel.getSqLite().getResYFromImage(imageId);
            Image img = new Image(new ByteArrayInputStream(dataModel.getSqLite().getImageBytes(dataModel.getSqLite().getImageId(traitement, nomImage))), resX, resY, true, true);
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/raytracingapp/View/image.fxml"));
                Parent root = loader.load();

                ImageController imageController = loader.getController();
                imageController.setImage(img);

                Stage optionsStage = new Stage();
                optionsStage.initModality(Modality.APPLICATION_MODAL);
                optionsStage.setTitle("Image");
                optionsStage.setScene(new Scene(root, dataModel.getSqLite().getResXFromImage(imageId), dataModel.getSqLite().getResYFromImage(imageId)));
                optionsStage.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void loadTableData() {
        dataModel.getSqLite().loadTableData(traitement, tableTraitement);
    }

    public void setTraitement(String traitement) {
        this.traitement = traitement;
    }

    public void setDataModel(DataModel dataModel) {
        this.dataModel = dataModel;
    }
}
