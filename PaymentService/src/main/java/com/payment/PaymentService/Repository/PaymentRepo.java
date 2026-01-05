package com.payment.PaymentService.Repository;

import com.payment.PaymentService.Model.PaymentModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepo extends JpaRepository<PaymentModel, Integer> {

    @Query("Select p From PaymentModel p where p.orderId =:id")
    Optional<PaymentModel> findByRazorPayId(@Param("id") String id);

    @Query("Select p from PaymentModel p where p.orderId = :orderId")
    PaymentModel findByorderId(@Param("orderId") String orderId);
}
