package ro.mpp2025.client.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.services.IService;
import ro.mpp2025.services.MyException;

import java.io.IOException;
import java.util.Optional;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private Label controlLabel;

    private IService service;
    private TripController tripController;
    private Parent mainParent;
    private final Stage userStage = new Stage();

    @FXML
    public void setService(IService service) {
        this.service = service;
    }

    public void setTripController(TripController tripController) {
        this.tripController = tripController;
    }

    public void setParent(Parent parent) {
        this.mainParent = parent;
    }

    @FXML
    private void handleLogin(ActionEvent actionEvent) {
        if (!usernameField.getText().isEmpty() && !passwordField.getText().isEmpty()) {
            try {
                SoftUser softUser = new SoftUser(usernameField.getText(),passwordField.getText());
                SoftUser loggedUser = service.login(softUser, tripController);

                if (loggedUser != null) {
                    Stage currentStage = (Stage) usernameField.getScene().getWindow();
                    currentStage.close();

                    userStage.setOnCloseRequest(event -> {
                        try {
                            service.logout(loggedUser, tripController);
                        } catch (MyException e) {
                            System.err.println("Logout error: " + e.getMessage());
                        }
                    });

                    userStage.setTitle("Welcome, " + loggedUser.getUsername());
                    if (userStage.getScene() == null) {
                        userStage.setScene(new Scene(mainParent, 1200, 800));
                    }
                    userStage.show();

                    tripController.setUser(loggedUser);
                    tripController.setStage(currentStage);
                    tripController.setUser(loggedUser);
                    tripController.init();
                }
            } catch (MyException e) {
                if (e.getMessage().contains("already logged in")) {
                    showAlert("Eroare de autentificare", "Acest utilizator este deja conectat!", Alert.AlertType.WARNING);
                } else {
                    showAlert("Eroare de autentificare", "Autentificare eșuată: " + e.getMessage(), Alert.AlertType.ERROR);
                }
                usernameField.clear();
                passwordField.clear();
            }
        } else {
            showAlert("Eroare", "Completați ambele câmpuri!", Alert.AlertType.WARNING);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
