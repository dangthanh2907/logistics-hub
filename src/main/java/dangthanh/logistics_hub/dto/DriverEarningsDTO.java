package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DriverEarningsDTO {
    private int month;
    private int year;
    private BigDecimal totalEarnings;
    private Long completedTrips;
    private Long total_trip;
}
