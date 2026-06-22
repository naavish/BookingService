package com.example.bookingservice.response;


import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class BookingResponse {
//    private Long bookingId;
    private Long userId;
    private Long eventId;
    private Long ticketCount;
    private BigDecimal totalPrice;
//    private String bookingStatus;
//    private String bookingDate;
//    private String event;
//    private VenueResponse venue;

}
