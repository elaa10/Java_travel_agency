package ro.mpp2025;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import ro.mpp2025.domain.Trip;

import java.util.concurrent.Callable;

public class TripClient {

    public static final String URL = "http://localhost:8080/trips";
    private final RestTemplate restTemplate = new RestTemplate();

    private <T> T execute(Callable<T> callable) {
        try {
            return callable.call();
        } catch (ResourceAccessException | HttpClientErrorException e) {
            throw new ServiceException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Trip[] getAll() {
        return execute(() -> restTemplate.getForObject(URL, Trip[].class));
    }

    public Trip getById(Long id) {
        return execute(() -> restTemplate.getForObject(String.format("%s/%d", URL, id), Trip.class));
    }

    public Trip create(Trip trip) {
        return execute(() -> restTemplate.postForObject(URL, trip, Trip.class));
    }

    public void update(Long id, Trip trip) {
        execute(() -> {
            restTemplate.put(String.format("%s/%d", URL, id), trip);
            return null;
        });
    }

    public void delete(Long id) {
        execute(() -> {
            restTemplate.delete(String.format("%s/%d", URL, id));
            return null;
        });
    }
}

