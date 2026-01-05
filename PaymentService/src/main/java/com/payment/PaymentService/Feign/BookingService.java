package com.payment.PaymentService.Feign;


import com.payment.PaymentService.DTO.BookingRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "BookingService")
public interface BookingService {

    @PostMapping("bookings/BookFlight")
    public ResponseEntity<?> bookFlight(@RequestBody BookingRequest request);
}
