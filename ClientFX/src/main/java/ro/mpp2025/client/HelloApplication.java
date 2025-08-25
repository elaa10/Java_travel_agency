package ro.mpp2025.client;

import ro.mpp2025.client.controller.TripController;
import ro.mpp2025.network.rpcprotocol.ServicesRpcProxy;
import ro.mpp2025.services.IService;
import ro.mpp2025.client.controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Properties;

public class HelloApplication extends Application {

    private static int defaultChatPort = 55555;
    private static String defaultServer = "localhost";

    public void start(Stage primaryStage) throws Exception {
        System.out.println("In start");

        Properties clientProps = new Properties();
        try {
            clientProps.load(HelloApplication.class.getResourceAsStream("/client.properties"));
            System.out.println("Client properties set.");
            clientProps.list(System.out);
        } catch (IOException e) {
            System.err.println("Cannot find client.properties " + e);
            return;
        }

        String serverIP = clientProps.getProperty("server.host", defaultServer);
        int serverPort = defaultChatPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("server.port"));
        } catch (NumberFormatException ex) {
            System.err.println("Wrong port number " + ex.getMessage());
            System.out.println("Using default port: " + defaultChatPort);
        }
        System.out.println("Using server IP " + serverIP);
        System.out.println("Using server port " + serverPort);


        IService service = new ServicesRpcProxy(serverIP, serverPort);

        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Parent loginRoot = loginLoader.load();
        LoginController loginController = loginLoader.getController();
        loginController.setService(service);


        FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/trips.fxml"));
        Parent mainParent = mainLoader.load();
        TripController tripController = mainLoader.getController();
        tripController.setService(service);


        loginController.setTripController(tripController);
        loginController.setParent(mainParent);


        primaryStage.setTitle("Autentificare");
        primaryStage.setScene(new Scene(loginRoot));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
