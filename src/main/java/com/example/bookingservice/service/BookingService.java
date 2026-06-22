package com.example.bookingservice.service;

import com.example.bookingservice.client.InventoryServiceClient;
import com.example.bookingservice.entity.CustomerEntity;
import com.example.bookingservice.event.BookingEvent;
import com.example.bookingservice.repository.CustomerRepository;
import com.example.bookingservice.request.BookingRequest;
import com.example.bookingservice.response.BookingResponse;
import com.example.bookingservice.response.InventoryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final CustomerRepository customerRepository;
    private final InventoryServiceClient inventoryServiceClient;
    private final KafkaTemplate<String , BookingEvent> KafkaTemplate;

    public BookingResponse createBooking(final BookingRequest bookingRequest){
        //check if user exists
        final CustomerEntity customerEntity = customerRepository.findById
                (bookingRequest.getUserId()).orElseThrow(
                        () -> new RuntimeException("User not found")
                );
        //check if there is enough inventory
        final InventoryResponse inventoryResponse = inventoryServiceClient.getInventory(bookingRequest.getEventId());
        System.out.println("Inventory Response" + inventoryResponse);

        if (inventoryResponse.getCapacity() < bookingRequest.getTicketCount()){
            throw new RuntimeException("not enough inventory");
        }
        //get event information to also get venue information
        //create booking
        final BookingEvent bookingEvent = createBookingEvent(bookingRequest , customerEntity , inventoryResponse);

        //send booking to order service on Kafka topic
        KafkaTemplate.send("booking",bookingEvent);
        log.info("Booking sent to Kafka: {}", bookingEvent);

        return BookingResponse.builder()
                .userId(bookingEvent.getUserId())
                .eventId(bookingRequest.getEventId())
                .ticketCount(bookingEvent.getTicketCount())
                .totalPrice(bookingEvent.getTotalPrice())
                .build( );
    }

    public BookingEvent createBookingEvent(final BookingRequest bookingRequest ,
                                           final CustomerEntity customerEntity,
                                           final InventoryResponse inventoryResponse) {
        return BookingEvent.builder()
                .userId(bookingRequest.getUserId())
                .eventId(bookingRequest.getEventId())
                .ticketCount(bookingRequest.getTicketCount())
                .totalPrice(inventoryResponse.getTicketPrice().multiply(BigDecimal.valueOf(bookingRequest.getTicketCount())))
                .build();
    }
}
