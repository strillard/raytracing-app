module raytracingapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires org.antlr.antlr4.runtime;
    requires jdk.compiler;
    requires java.sql;
    requires tomlj;
    requires java.desktop;

    exports raytracingapp;
    opens raytracingapp to javafx.fxml;
    exports raytracingapp.controller;
    opens raytracingapp.controller to javafx.fxml;
    exports raytracingapp.model;
    opens raytracingapp.model to javafx.fxml;
}