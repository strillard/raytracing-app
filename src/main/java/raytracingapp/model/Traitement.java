package raytracingapp.model;

import javafx.scene.image.Image;

public class Traitement {
    private String nomImage;
    private int nbRayons;
    private int tpsExecution;
    private Image image;
    private int x;
    private int y;
    private int profondeur;

    public Traitement(String nomImage, int nbRayons, int tpsExecution, Image image, int x, int y, int profondeur) {
        this.nomImage = nomImage;
        this.nbRayons = nbRayons;
        this.tpsExecution = tpsExecution;
        this.image = image;
        this.x = x;
        this.y = y;
        this.profondeur = profondeur;
    }

    public String getNomImage() {
        return nomImage;
    }

    public int getNbRayons() {
        return nbRayons;
    }

    public int getTpsExecution() {
        return tpsExecution;
    }

    public Image getImage() {
        return image;
    }

    public int getX() {return x;}

    public int getY() {return y;}

    public int getProfondeur() {return profondeur;}
}