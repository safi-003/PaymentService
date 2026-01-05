package com.payment.PaymentService.Feign;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "FlightService")
public interface FlightService {


}
