package ro.mpp2025;

import org.springframework.web.client.RestClientException;
import ro.mpp2025.domain.Trip;

import java.time.LocalDateTime;

public class StartRestClient {

    private static final TripClient tripClient = new TripClient();

    public static void main(String[] args) {
        Trip newTrip = new Trip("Castelul Corvinilor", "AutoTrans", LocalDateTime.of(2025, 6, 15, 8, 0), 200.0, 50);
        Trip update = new Trip("Castelul Corvinilor", "Update", LocalDateTime.of(2025, 6, 15, 8, 0), 200.0, 50);

        try {
            // Create
            Trip created = tripClient.create(newTrip);
            show(() -> System.out.println("Created: " + created));

            // Update
            created.setPrice(250.0);
            tripClient.update(created.getId(), update);
            show(() -> System.out.println("Updated: " + tripClient.getById(created.getId())));

            // Get all
            show(() -> {
                Trip[] all = tripClient.getAll();
                System.out.println("All trips:");
                for (Trip t : all) {
                    System.out.println(t);
                }
            });

            // Delete
            tripClient.delete(created.getId());
            System.out.println("Deleted trip with id: " + created.getId());

            // Get all
            show(() -> {
                Trip[] all = tripClient.getAll();
                System.out.println("All trips:");
                for (Trip t : all) {
                    System.out.println(t);
                }
            });

            // Try to get the deleted trip
            show(() -> {
                System.out.println("Trying to get deleted trip...");
                Trip result = tripClient.getById(created.getId());
                System.out.println("Trip after delete: " + result); // nu ajunge aici
            });

        } catch (RestClientException e) {
            System.out.println("Rest exception: " + e.getMessage());
        }
    }

    private static void show(Runnable r) {
        try {
            r.run();
        } catch (ServiceException e) {
            System.out.println("Service exception: " + e.getMessage());
        }
    }
}

