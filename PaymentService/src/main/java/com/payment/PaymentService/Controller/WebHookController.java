package com.payment.PaymentService.Controller;

import com.payment.PaymentService.Model.PaymentModel;
import com.payment.PaymentService.Repository.PaymentRepo;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.razorpay.Utils;

import java.util.Optional;

@RestController
@RequestMapping("/payments/Webhook")
public class WebHookController {

    @Value("${WEBHOOK_SECRET}")
    private String webHookSecret;

    @Autowired
    private PaymentRepo paymentRepo;

    @PostMapping("/verifyPayload")
    public ResponseEntity<?> verifyWebHookReq(@RequestBody String payload, @RequestHeader("X-Razorpay-Signature") String Signature){

        System.out.println("Webhook is hit");

        try{
            Utils.verifySignature(payload, Signature, webHookSecret);

            JSONObject json = new JSONObject(payload);

            System.out.println(json);
            String event = json.getString("event");

            JSONObject orderEntity = json
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            String razorpayOrderId = orderEntity.getString("order_id");

            PaymentModel entry = paymentRepo.findByRazorPayId(razorpayOrderId).orElseThrow();

            if(event.equals("payment.captured")){
                entry.setStatus("SUCCESSFUL");
            } else{
                entry.setStatus("FAILED");
            }

            paymentRepo.save(entry);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Webhook processed");

            }catch (RazorpayException e){

                return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Invalid webhook signature");

        }
    }
}
