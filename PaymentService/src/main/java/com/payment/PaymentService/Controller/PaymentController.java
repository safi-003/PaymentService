package com.payment.PaymentService.Controller;

import com.payment.PaymentService.DTO.PaymentRequest;
import com.payment.PaymentService.Service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
//@CrossOrigin(origins = {"http://localhost:5173", "https://neon-shortbread-f02353.netlify.app"})
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestParam int amount) throws RazorpayException {

        return paymentService.createOrder(amount);

    }

    @PostMapping("/PaymentStatus")
    public ResponseEntity<?> findStatusOfOrderId(@RequestBody PaymentRequest paymentRequest){

        System.out.println("Verifying payemnt status");
        return paymentService.checkPaymentStatus(paymentRequest);
    }
}
