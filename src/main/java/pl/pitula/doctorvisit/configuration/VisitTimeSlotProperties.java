package pl.pitula.doctorvisit.configuration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "visit.hours")
@Getter
@Setter
public class VisitTimeSlotProperties {

    private int startHour;
    private int endHour;
    private int minuteStep;
    private int endMinutes;
    private int startMinutes;
}
