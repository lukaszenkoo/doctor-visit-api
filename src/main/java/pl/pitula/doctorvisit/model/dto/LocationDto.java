package pl.pitula.doctorvisit.model.dto;
import pl.pitula.doctorvisit.model.Location;

public record LocationDto(Long id, String name, String city) {
    public static LocationDto toDto(Location location) {
        return new LocationDto(
                location.getId(),
                location.getName(),
                location.getCity());
    }
}
