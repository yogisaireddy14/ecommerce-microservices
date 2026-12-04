
package com.changeradar.orders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private static final String SERVICE = "order-service";

    private final RestClient restClient;
    private final String cartServiceUrl;

    public OrdersController(
            RestClient.Builder builder,
            @Value("${services.cart.url:http://localhost:8085}")
            String cartServiceUrl) {

        this.restClient = builder.build();
        this.cartServiceUrl = cartServiceUrl;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "service", SERVICE,
                "status", "UP",
                "description", "Order orchestration and lifecycle",
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", SERVICE,
                "description", "Order orchestration and lifecycle",
                "port", 8086
        );
    }

    @PostMapping("/simulate")
    public Map<String, Object> simulate(
            @RequestBody(required = false) Map<String, Object> payload) {
        return Map.of(
                "service", SERVICE,
                "simulationId", UUID.randomUUID().toString(),
                "accepted", true,
                "input", payload == null ? Map.of() : payload,
                "timestamp", Instant.now().toString()
        );
    }

    // NEW: Order placement with checkout verification
    @PostMapping("/place")
    public Map<String, Object> placeOrder(
            @RequestBody Map<String, Object> payload) {

        if (payload == null
                || payload.get("couponCode") == null
                || payload.get("cartTotal") == null) {
            throw new IllegalArgumentException(
                    "couponCode and cartTotal are required"
            );
        }

        Map<String, Object> checkout = restClient.post()
                .uri(cartServiceUrl + "/api/cart/checkout/preview")
                .body(payload)
                .retrieve()
                .body(Map.class);

        if (checkout == null) {
            throw new IllegalStateException(
                    "Cart service returned an empty response"
            );
        }

        if (!Boolean.TRUE.equals(checkout.get("eligible"))) {
            throw new IllegalArgumentException(
                    "Order rejected: promotion eligibility failed"
            );
        }

        BigDecimal discountedSubtotal = new BigDecimal(
                checkout.get("discountedSubtotal").toString()
        );

        BigDecimal shippingAmount = new BigDecimal(
                checkout.get("shippingAmount").toString()
        );

        BigDecimal taxAmount = new BigDecimal(
                checkout.get("taxAmount").toString()
        );

        BigDecimal reportedTotal = new BigDecimal(
                checkout.get("finalPayableAmount").toString()
        );

        // Verify the checkout calculation before accepting the order.
        BigDecimal verifiedTotal = discountedSubtotal
                .add(shippingAmount)
                .add(taxAmount);

        if (verifiedTotal.compareTo(reportedTotal) != 0) {
            throw new IllegalStateException(
                    "Checkout amount verification failed"
            );
        }

        return Map.of(
                "service", SERVICE,
                "orderId", UUID.randomUUID().toString(),
                "orderStatus", "ACCEPTED",
                "paymentStatus", "PENDING",
                "currency", "INR",
                "checkoutDetails", checkout,
                "createdAt", Instant.now().toString()
        );
    }

    @GetMapping("/failure")
    public Map<String, Object> failure() {
        throw new IllegalStateException(
                "Intentional ChangeRadar test failure from " + SERVICE
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleInvalidInput(
            IllegalArgumentException ex) {
        return Map.of(
                "service", SERVICE,
                "error", ex.getMessage(),
                "timestamp", Instant.now().toString()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleFailure(IllegalStateException ex) {
        return Map.of(
                "service", SERVICE,
                "error", ex.getMessage(),
                "timestamp", Instant.now().toString()
        );
    }
}
