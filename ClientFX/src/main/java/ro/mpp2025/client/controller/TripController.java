package ro.mpp2025.client.controller;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ro.mpp2025.domain.Reservation;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.services.IObserver;
import ro.mpp2025.services.IService;
import ro.mpp2025.services.MyException;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class TripController implements Initializable, IObserver {

    private SoftUser currentUser;
    private IService service;
    private Stage loginStage;

    @FXML
    private TableView<Trip> tripsTable;
    @FXML
    private TableColumn<Trip, String> touristAttractionColumn;
    @FXML
    private TableColumn<Trip, String> transportCompanyColumn;
    @FXML
    private TableColumn<Trip, String> departureTimeColumn;
    @FXML
    private TableColumn<Trip, Double> priceColumn;
    @FXML
    private TableColumn<Trip, Integer> availableSeatsColumn;

    @FXML
    private TableView<Trip> searchResultsTable;
    @FXML
    private TableColumn<Trip, String> searchTouristAttractionColumn;
    @FXML
    private TableColumn<Trip, String> searchTransportCompanyColumn;
    @FXML
    private TableColumn<Trip, String> searchDepartureTimeColumn;
    @FXML
    private TableColumn<Trip, Double> searchPriceColumn;
    @FXML
    private TableColumn<Trip, Integer> searchAvailableSeatsColumn;

    @FXML
    private TextField txtTouristAttraction;
    @FXML
    private TextField txtStartHour;
    @FXML
    private TextField txtEndHour;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField clientNameField;
    @FXML
    private TextField clientPhoneField;
    @FXML
    private TextField ticketCountField;

    ObservableList<Trip> tripList;
    ObservableList<Trip> searchTripList;

    public TripController() {}

    @FXML
    public void setService(IService service) {
        this.service = service;
    }

    @FXML
    public void setUser(SoftUser user) {
        this.currentUser = user;
    }

    @FXML
    public void setStage(Stage stage) {
        this.loginStage = stage;
    }

    private void showAllTrips() throws MyException {
        List<Trip> allTrips = (List<Trip>) this.service.getAllTrips();
        tripList = FXCollections.observableArrayList(allTrips);
        tripsTable.setItems(tripList);
    }

    @FXML
    public void initializeTable() {
        touristAttractionColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTouristAttraction()));
        transportCompanyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTransportCompany()));
        departureTimeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDepartureTime().toString()));
        priceColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getPrice()));
        availableSeatsColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getAvailableSeats()));

        searchTouristAttractionColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTouristAttraction()));
        searchTransportCompanyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTransportCompany()));
        searchDepartureTimeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDepartureTime().toString()));
        searchPriceColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getPrice()));
        searchAvailableSeatsColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getAvailableSeats()));
    }

    @FXML
    private void searchTrips() throws MyException {
        String objective = txtTouristAttraction.getText();
        int startHour;
        int endHour;
        try {
            startHour = Integer.parseInt(txtStartHour.getText());
            endHour = Integer.parseInt(txtEndHour.getText());
        } catch (NumberFormatException e) {
            showError("Please enter valid start and end hours.");
            return;
        }
        LocalDate date = datePicker.getValue();

        if (date == null) {
            showError("Please select a date.");
            return;
        }

        List<Trip> trips = (List<Trip>) this.service.searchTripsByObjectiveAndTime(objective, date, startHour, endHour);
        searchTripList = FXCollections.observableArrayList(trips);
        searchResultsTable.setItems(searchTripList);
    }

    @FXML
    private void makeReservation() {
        Trip selectedTrip = tripsTable.getSelectionModel().getSelectedItem();

        if (selectedTrip == null) {
            showError("Please select a trip to reserve.");
            return;
        }

        String clientName = clientNameField.getText();
        String clientPhone = clientPhoneField.getText();
        int ticketCount;

        try {
            ticketCount = Integer.parseInt(ticketCountField.getText());
        } catch (NumberFormatException e) {
            showError("Please enter a valid number for tickets.");
            return;
        }

        try {
            service.makeReservation(clientName, clientPhone, ticketCount, selectedTrip);
            List<Trip> showDTOS = (List<Trip>) this.service.getAllTrips();
            tripList = FXCollections.observableArrayList(showDTOS);
            tripsTable.setItems(tripList);
            showInfo("Reservation successful!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (MyException e) {
            throw new RuntimeException(e);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void logout() {
        try {
            service.logout(currentUser, this);

            Stage currentStage = (Stage) tripsTable.getScene().getWindow();
            currentStage.close();

            FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent loginRoot = loginLoader.load();
            LoginController loginController = loginLoader.getController();
            loginController.setService(service);

            FXMLLoader tripsLoader = new FXMLLoader(getClass().getResource("/trips.fxml"));
            Parent tripsRoot = tripsLoader.load();
            TripController newTripController = tripsLoader.getController();
            newTripController.setService(service);  // FOARTE IMPORTANT
            loginController.setTripController(newTripController);
            loginController.setParent(tripsRoot);

            Stage loginStage = new Stage();
            loginStage.setTitle("Autentificare");
            loginStage.setScene(new Scene(loginRoot));
            loginStage.show();

        } catch (Exception e) {
            showError("Eroare la logout: " + e.getMessage());
        }
    }

    public void init() {
        try {
            initializeTable();
            showAllTrips();
        } catch (MyException e) {
            showError("Could not load trips: " + e.getMessage());
        }
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (this.service != null && this.currentUser != null) {
            try {
                initializeTable();
                showAllTrips();
            } catch (MyException e) {
                showError("Could not load trips: " + e.getMessage());
            }
        }
    }

    @Override
    public void reservationMade(Reservation reservation) throws MyException {
        Platform.runLater(() -> {
            tripList.replaceAll(trip ->
            {
                try {
                    return trip.getId().equals(reservation.getTrip().getId()) ?
                            service.getTripById(trip.getId()) : trip;
                } catch (MyException e) {
                    throw new RuntimeException(e);
                }
            });

            if (searchTripList != null) {
                searchTripList.replaceAll(trip ->
                {
                    try {
                        return trip.getId().equals(reservation.getTrip().getId()) ?
                                service.getTripById(trip.getId()) : trip;
                    } catch (MyException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        });
    }
}
