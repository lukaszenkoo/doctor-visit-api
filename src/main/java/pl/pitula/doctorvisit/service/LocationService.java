package pl.pitula.doctorvisit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.model.dto.LocationDto;
import pl.pitula.doctorvisit.repository.LocationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository repository;

    @Transactional(readOnly = true)
    public List<LocationDto> getAll(){
        return repository.findAll().stream()
                .map(LocationDto::toDto)
                .toList();
    }
}
