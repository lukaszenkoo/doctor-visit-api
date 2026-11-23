package pl.pitula.doctorvisit.model.mapper;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import pl.pitula.doctorvisit.exceptionshandling.InvalidDateRangeException;
import pl.pitula.doctorvisit.model.dto.VisitFilterDto;

import java.time.LocalDateTime;

@Component
@AllArgsConstructor
public class VisitFilterHelper {
    public void validate(VisitFilterDto filter) {

        validateDateRange(filter);
    }

    private void validateDateRange(VisitFilterDto filter) {

        if (filter.getDateFrom() != null && filter.getDateTo() != null) {
            if (filter.getDateFrom().isAfter(filter.getDateTo())) {
                throw new InvalidDateRangeException(
                        filter.getDateFrom(),
                        filter.getDateTo());
            }
        }
    }

    public String blankToNull(String value) {
        if (value != null && value.isBlank()) {
            return null;
        }
        return value;
    }

    public LocalDateTime getDateFrom(VisitFilterDto filter) {
        if (filter.getDateFrom() != null) {
            return filter.getDateFrom().atStartOfDay();
        }
        return null;
    }

    public LocalDateTime getDateTo(VisitFilterDto filter) {
        if (filter.getDateTo() != null) {
            return filter.getDateTo().atTime(23, 59, 59);
        }
        return null;
    }
}