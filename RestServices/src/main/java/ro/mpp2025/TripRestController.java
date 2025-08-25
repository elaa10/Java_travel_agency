package ro.mpp2025;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.persistance.repository.ITripRepository;

@RestController
@RequestMapping("/trips")
public class TripRestController {

    @Autowired
    private ITripRepository tripRepo;

    @GetMapping
    public Iterable<Trip> getAll() {
        return tripRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Trip trip = tripRepo.findOne(id);
        if (trip == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(trip);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Trip trip) {
        boolean success = tripRepo.save(trip);
        if (!success)
            return ResponseEntity.internalServerError().build();
        return ResponseEntity.status(201).body(trip);  // trip conține ID-ul generat
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Trip trip) {
        trip.setId(id);
        boolean success = tripRepo.update(trip);
        return success ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        boolean success = tripRepo.delete(id);
        return success ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
