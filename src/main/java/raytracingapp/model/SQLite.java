package raytracingapp.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SQLite {
    public static final String URL = "jdbc:sqlite:database.db";
    private final String dbName = "Traitements";
    private final String databaseSetup = "Create table if not exists " + dbName + "(id INTEGER Primary Key, traitement varchar(250) not null, nom_image varchar(250) not null, image BLOB not null, profondeur int not null, nb_rayons int not null, tps_execution int not null, res_x int not null, res_y int not null);";

    public SQLite() {
        try (var conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(databaseSetup);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void insertData(String traitement, String nomImage, String cheminImage,int profondeur, int nbRayons, int tpsExecution, int resX, int resY) {
        String sql = "Insert into " + dbName + "(traitement, nom_image, image, profondeur, nb_rayons, tps_execution, res_x, res_y) VALUES (?,?,?,?,?,?,?,?)";

        try (var conn = DriverManager.getConnection(URL);
             var pstmt = conn.prepareStatement(sql)) {
            FileInputStream fis = new FileInputStream(new File(cheminImage));

            pstmt.setString(1, traitement);
            pstmt.setString(2, nomImage);
            pstmt.setBinaryStream(3, fis, (int) new File(cheminImage).length());
            pstmt.setInt(4, profondeur);
            pstmt.setInt(5, nbRayons);
            pstmt.setInt(6, tpsExecution);
            pstmt.setInt(7, resX);
            pstmt.setInt(8, resY);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void deleteAllRows() {
        String sql = "Delete from " + dbName;
        try (var conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void deleteTraitement(String traitement) {
        String sql = "Delete from " + dbName + " where traitement = ?";
        try (var conn = DriverManager.getConnection(URL);
             var pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, traitement);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public int getImageId(String traitement, String nomImage) {
        String sql = "Select id from " + dbName + " where traitement = ? and nom_image = ?";
        int id = 0;
        try (var conn = DriverManager.getConnection(URL);
             var stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, traitement);
            stmt.setString(2, nomImage);

            var rs = stmt.executeQuery();

            while (rs.next()) {
                id = rs.getInt("id");
            }
            return id;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return -1;
        }
    }

    public int getResXFromImage(int imgId) {
        String sql = "Select res_x from " + dbName + " where id = ?";
        int res = 0;
        try (var conn = DriverManager.getConnection(URL);
             var stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, imgId);
            var rs = stmt.executeQuery();

            while (rs.next()) {
                res = rs.getInt("res_x");
            }
            return res;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return -1;
        }

    }

    public int getResYFromImage(int imgId) {
        String sql = "Select res_y from " + dbName + " where id = ?";
        int res = 0;
        try (var conn = DriverManager.getConnection(URL);
             var stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, imgId);

            var rs = stmt.executeQuery();

            while (rs.next()) {
                res = rs.getInt("res_y");
            }
            return res;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return -1;
        }

    }

    public void loadTableData(String nomTraitement, TableView<Traitement> traitementTableView ) {
        String sql = "SELECT * from " + dbName + " where traitement = ?";
        ObservableList<Traitement> data = FXCollections.observableArrayList();

        try (var conn = DriverManager.getConnection(SQLite.URL);
             var stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomTraitement);

            var rs = stmt.executeQuery();

            while (rs.next()) {
                String nomImage = rs.getString("nom_image");
                int nbRayons = rs.getInt("nb_rayons");
                int tpsExecution = rs.getInt("tps_execution");
                byte[] imageBytes = rs.getBytes("image");
                Image image = new Image(new ByteArrayInputStream(imageBytes), 250, 250, true, true);
                int resX = rs.getInt("res_x");
                int resY = rs.getInt("res_y");
                int profondeur = rs.getInt("profondeur");
                Traitement traitement = new Traitement(nomImage, nbRayons, tpsExecution, image, resX, resY, profondeur);
                data.add(traitement);
            }

            traitementTableView.setItems(data);


        } catch (SQLException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }


    public boolean traitementExists(String traitement) {
        String sql = "SELECT COUNT(*) FROM " + dbName + " WHERE traitement = ?";
        try (var conn = DriverManager.getConnection(URL);
             var stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, traitement);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }


    public byte[] getImageBytes(int imageId) {
        String sql = "SELECT image FROM " + dbName + " WHERE id = ?";
        try (var conn = DriverManager.getConnection(URL);
             var stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, imageId);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBytes("image");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    public List<String> getTraitements() {
        String sql = "SELECT distinct traitement from " + dbName;
        List<String> traitements = new ArrayList<>();

        try (var conn = DriverManager.getConnection(SQLite.URL);
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nomTraitement = rs.getString("traitement");
                traitements.add(nomTraitement);
            }
            return traitements;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return traitements;
    }
}
