package com.payment.PaymentService.Service;

import com.payment.PaymentService.DTO.BookingRequest;
import com.payment.PaymentService.DTO.PaymentRequest;
import com.payment.PaymentService.DTO.RazorpayOrderResponse;
import com.payment.PaymentService.Feign.BookingService;
import com.payment.PaymentService.Model.PaymentModel;
import com.payment.PaymentService.Repository.PaymentRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepo paymentRepo;

    private final RazorpayClient razorpayClient;

    @Autowired
    private BookingService bookingService;

    @Value("${RAZORPAY_KEY_ID}")
    private String razorpayKey;

    public PaymentService(@Value("${RAZORPAY_KEY_ID}") String key, @Value("${RAZORPAY_SECRET}") String secretKey) throws RazorpayException {

        System.out.println(key);
        System.out.println(secretKey);
        this.razorpayClient = new RazorpayClient(key, secretKey);
    }

    // INITIATING PAYMENT REQUEST
    public ResponseEntity<?> createOrder(int amount) throws RazorpayException {
// 1️⃣ Create Razorpay order
        long amountInPaise = amount * 100;

        JSONObject options = new JSONObject();
        options.put("amount", amountInPaise);
        options.put("currency", "INR");

        Order order = razorpayClient.orders.create(options);

// 2️⃣ Extract values safely
        String orderId = order.get("id").toString();
        String currency = order.get("currency");

// 3️⃣ Save payment record
        PaymentModel booking = new PaymentModel();
        booking.setBookingAmount(amount);        // rupees
        booking.setOrderId(orderId);
        booking.setStatus("PENDING");

        paymentRepo.save(booking);

// 4️⃣ Build response DTO
        RazorpayOrderResponse orderResponse = new RazorpayOrderResponse();

        orderResponse.setKey(razorpayKey);       // injected via @Value
        orderResponse.setOrder_id(orderId);
        orderResponse.setAmount(amountInPaise);  // paise
        orderResponse.setCurrency(currency);
//        orderResponse.setCallback_url("http://localhost:8080/Webhook/verifyPayload");

// 5️⃣ Return response
        return ResponseEntity.ok(orderResponse);


    }


    public ResponseEntity<?> checkPaymentStatus(PaymentRequest paymentRequest) {

        System.out.println(paymentRequest.getOrderId());
        PaymentModel payment = paymentRepo.findByorderId(paymentRequest.getOrderId());

        BookingRequest request = new BookingRequest();

        if(payment == null){
            System.out.println("No payment found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No payment found");
        }

        if(payment.getStatus() == "PENDING") {
            System.out.println("Payment is pending");
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body("Payment failed");
        }

            System.out.println("Payment successfull");

            request.setFlightId(paymentRequest.getFlightId());
            request.setSeats(paymentRequest.getSeats());
            request.setUserId(paymentRequest.getUserId());
            request.setPaymentId(payment.getId());
            request.setEmailId(paymentRequest.getEmailId());

            System.out.println(request.getPaymentId());
            System.out.println(request.getSeats());
            System.out.println(request.getUserId());
            System.out.println(request.getFlightId());

        return bookingService.bookFlight(request);
    }
}
