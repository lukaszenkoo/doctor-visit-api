package pl.pitula.doctorvisit.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "visit.duration")
@Getter
@Setter
public class VisitDurationProperties {

    private int duration;

}
