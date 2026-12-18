package raytracingapp.controller;

import raytracingapp.model.DataModel;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.tomlj.Toml;
import org.tomlj.TomlParseResult;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MainController {

    private final String RESOURCES_PATH = "src/main/resources/raytracingapp/";

    @FXML
    private Button modifierButton;
    @FXML
    private Button genererButton;
    @FXML
    private Text resText;
    @FXML
    private Text cheminText;
    @FXML
    private Text profondeurDepartText;
    @FXML
    private Text profondeurFinText;
    @FXML
    private Text nomImageText;
    @FXML
    private Text nomtraitementText;
    @FXML
    private ImageView image;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Button annulerButton;
    @FXML
    private Text profondeurActuelleText;
    @FXML
    private Menu afficherTraitementMenu;
    @FXML
    private MenuItem supprimerTraitementsIem;
    @FXML
    private Menu supprimerTraitementMenu;

    private DataModel dataModel;

    private Process process;
    private Task<Void> progressTask;

    private int resX;
    private int resY;
    private String chemin;
    private int profDepart;
    private int profFin;
    private String nomImage;
    private String nomTraitement;

    @FXML
    public void initialize() {

    }

    public void setDataModel(DataModel dataModel) {
        this.dataModel = dataModel;

        updateTexts();
    }


    public void updateTexts() {
        resX = dataModel.getResX();
        resY = dataModel.getResY();
        chemin = dataModel.getPath();
        profDepart = dataModel.getStartDepth();
        profFin = dataModel.getEndDepth();
        nomImage = dataModel.getImageName();
        nomTraitement = dataModel.getProcessingName();

        resText.setText(resX + " x " + resY);
        cheminText.setText(chemin);
        profondeurDepartText.setText("Départ : " + profDepart);
        profondeurFinText.setText("Fin : " + profFin);
        nomImageText.setText(nomImage);
        nomtraitementText.setText(nomTraitement);
        cheminText.setText(chemin);
        // TODO
        // mettre une constante dans DataModel pour la valeur par defaut quand pas de chmin selectionné
        genererButton.setDisable(cheminText.getText().equals("chemin/vers/scene"));

    }

    @FXML
    private void onSupprimerTraitementsClicked() {
        dataModel.getSqLite().deleteAllRows();
    }

    @FXML
    private void onGenererButtonClicked() {
        progressTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    annulerButton.setDisable(false);
                    annulerButton.setVisible(true);
                    profondeurActuelleText.setDisable(false);
                    profondeurActuelleText.setVisible(true);

                    for (int i = profDepart; i <= profFin; i++) {
                        profondeurActuelleText.setText(i + "/" + profFin);
                        String os = System.getProperty("os.name").toLowerCase();

                        if (os.contains("windows")) {
                            process = new ProcessBuilder(RESOURCES_PATH + "ray.exe", chemin, (String.valueOf(resX)), (String.valueOf(resY)), (String.valueOf(i)), RESOURCES_PATH + "images/" + nomImage + i, "-p").start();
                        }
                        else if (os.contains("linux")) {
                            process = new ProcessBuilder(RESOURCES_PATH + "ray", chemin, (String.valueOf(resX)), (String.valueOf(resY)), (String.valueOf(i)), RESOURCES_PATH + "images/" + nomImage + i, "-p").start();
                        }
                        else {
                            throw new IOException("OS non supporté : " + os);
                        }

                        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                        BufferedReader readerrr = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            System.out.print("\r" + line);
                            if (line.contains("/")) {
                                String[] parts = line.split("/");
                                int calculatedPixels = Integer.parseInt(parts[0]);
                                updateProgress(calculatedPixels, Integer.parseInt(parts[1]));
                            }
                        }

                        while ((line = readerrr.readLine()) != null) {
                            System.err.println(line);
                        }


                        process.waitFor();

                        if (process.exitValue() == 0) {
                            File imageFile = new File(RESOURCES_PATH + "images/" + nomImage + i + ".bmp");
                            File infFile = new File(RESOURCES_PATH + "images/" + nomImage + i + ".toml");
                            Image newImage = new Image(imageFile.toURI().toString(), 450, 300, false, true);
                            image.setImage(newImage);

                            String tomlContent = Files.readString(Path.of(RESOURCES_PATH + "images/" + nomImage + i + ".toml"));
                            TomlParseResult result = Toml.parse(tomlContent);
                            int rays = result.getLong("rayons.total_rayons").intValue();
                            int execTime = result.getLong("temps.temps_execution").intValue();

                            dataModel.getSqLite().insertData(nomTraitement, nomImage + i, RESOURCES_PATH + "images/" + nomImage + i + ".bmp", i, rays, execTime, resX, resY);

                            imageFile.delete();
                            infFile.delete();
                        }
                    }


                } catch (IOException | InterruptedException e) {
                    System.out.println(e.toString());
                    System.err.println("Erreur : la tache a été annulée");

                } catch (Exception e) {
                    System.err.println(e.getMessage());
                    e.printStackTrace();
                }
                return null;
            }
        };

        new Thread(progressTask).start();
        progressTask.setOnSucceeded(event -> onTaskSucceeded());
        progressTask.setOnCancelled(event -> {
            profondeurActuelleText.setText(" ❌ ");

        });

        progressBar.progressProperty().bind(progressTask.progressProperty());

    }

    private void onTaskSucceeded() {
        annulerButton.setVisible(false);
        profondeurActuelleText.setText(" ✔ ");
    }

    @FXML
    private void onModifierButtonClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/raytracingapp/View/image_settings.fxml"));
            Parent root = loader.load();

            ImageSettingsController parametreImageController = loader.getController();
            parametreImageController.setMainController(this);
            parametreImageController.setDataModel(dataModel);

            Stage optionsStage = new Stage();
            optionsStage.initModality(Modality.APPLICATION_MODAL);
            optionsStage.setTitle("Paramètres de l'image");
            optionsStage.setScene(new Scene(root, 800, 400));
            parametreImageController.setStage(optionsStage);
            parametreImageController.setMainController(this);

            optionsStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onAnnulerButtonClicked() {
        if (process != null) {
            process.destroy();
        }
        progressTask.cancel();
        progressBar.progressProperty().unbind();
        progressBar.setProgress(0);
        annulerButton.setVisible(false);
        annulerButton.setDisable(true);
    }

    @FXML
    private void onAfficherTraitementShown() {
        afficherTraitementMenu.getItems().clear();

        for (String traitement : this.dataModel.getSqLite().getTraitements()) {
            MenuItem item = new MenuItem(traitement);
            item.addEventHandler(ActionEvent.ACTION, new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    openTraitementWindow(traitement);
                }
            });
            afficherTraitementMenu.getItems().add(item);

        }
    }

    @FXML
    private void onSupprimerTraitementShown() {
        supprimerTraitementMenu.getItems().clear();

        for (String traitement : this.dataModel.getSqLite().getTraitements()) {
            MenuItem item = new MenuItem(traitement);
            item.addEventHandler(ActionEvent.ACTION, new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    dataModel.getSqLite().deleteTraitement(traitement);
                }
            });
            supprimerTraitementMenu.getItems().add(item);
        }
    }

    private void openTraitementWindow(String nomTraitement) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/raytracingapp/View/display_treatment.fxml"));
            Parent root = loader.load();

            TreatmentController traitementController = loader.getController();
            traitementController.setTraitement(nomTraitement);
            traitementController.setDataModel(dataModel);
            traitementController.loadTableData();

            Stage optionsStage = new Stage();
            optionsStage.initModality(Modality.APPLICATION_MODAL);
            optionsStage.setTitle(nomTraitement);
            optionsStage.setScene(new Scene(root, 1200, 720));

            optionsStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
