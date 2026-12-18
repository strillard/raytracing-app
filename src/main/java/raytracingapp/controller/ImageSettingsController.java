package raytracingapp.controller;

import raytracingapp.model.DataModel;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class ImageSettingsController {

    @FXML
    private Spinner resXSpinner;
    @FXML
    private Spinner resYSpinner;
    @FXML
    private Spinner profDepartSpinner;
    @FXML
    private Spinner profFinSpinner;
    @FXML
    private TextField nomImageField;
    @FXML
    private TextField nomTraitementField;
    @FXML
    private TextField cheminSceneField;
    @FXML
    private Text traitementErrorText;
    @FXML
    private Button enregistrerButton;

    private DataModel dataModel;

    private Stage stage;
    private MainController mainController;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setDataModel(DataModel dataModel) {
        this.dataModel = dataModel;
        initializeFields();
    }

    private void initializeFields() {

        resXSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999999, 0));
        resYSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999999, 0));
        profDepartSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999999, dataModel.getStartDepth()));
        profFinSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999999, dataModel.getEndDepth()));

        profFinSpinner.valueProperty().addListener((obs, oldValue, newValue) -> {
            if ((int) newValue < (int) profDepartSpinner.getValue()) {
                profFinSpinner.getValueFactory().setValue((int) profDepartSpinner.getValue());
            }
        });

        profDepartSpinner.valueProperty().addListener((obs, oldValue, newValue) -> {
            if ((int) profFinSpinner.getValue() < (int) profDepartSpinner.getValue()) {
                profFinSpinner.getValueFactory().setValue((int) profDepartSpinner.getValue());
            }
        });
        resXSpinner.getValueFactory().setValue(dataModel.getResX());
        resYSpinner.getValueFactory().setValue(dataModel.getResY());
        nomImageField.setText(dataModel.getImageName());
        nomTraitementField.setText(dataModel.getProcessingName());
        cheminSceneField.setText(dataModel.getPath());

        if (dataModel.getSqLite().traitementExists(nomTraitementField.getText())) {
            traitementErrorText.setVisible(true);
            enregistrerButton.setDisable(true);
        } else {
            traitementErrorText.setVisible(false);
            enregistrerButton.setDisable(false);
        }

        nomTraitementField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (dataModel.getSqLite().traitementExists(newValue)) {
                traitementErrorText.setVisible(true);
                enregistrerButton.setDisable(true);
            } else {
                traitementErrorText.setVisible(false);
                enregistrerButton.setDisable(false);
            }
        });


    }

    @FXML
    private void onSaveButtonClicked() {
        dataModel.setResX((int) resXSpinner.getValue());
        dataModel.setResY((int) resYSpinner.getValue());
        dataModel.setStartDepth((int) profDepartSpinner.getValue());
        dataModel.setEndDepth((int) profFinSpinner.getValue());
        dataModel.setImageName(nomImageField.getText());
        dataModel.setProcessingName(nomTraitementField.getText());
        dataModel.setPath(cheminSceneField.getText());
        mainController.updateTexts();
        stage.close();
    }

    @FXML
    private void onOuvrirSceneButtonClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Ouvrir fichier scene");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("TOML files", "*.toml"));
        try {
            cheminSceneField.setText(fileChooser.showOpenDialog(stage).toString());
        } catch (RuntimeException e) {
            cheminSceneField.setText("");
        }

    }
}