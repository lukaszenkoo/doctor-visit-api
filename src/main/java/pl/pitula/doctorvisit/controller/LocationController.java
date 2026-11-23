package pl.pitula.doctorvisit.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.pitula.doctorvisit.model.dto.LocationDto;
import pl.pitula.doctorvisit.service.LocationService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class LocationController {
    private final LocationService service;

    @GetMapping
    public ResponseEntity<List<LocationDto>> getLocations() {
        return ResponseEntity.ok(service.getAll());
    }
}
