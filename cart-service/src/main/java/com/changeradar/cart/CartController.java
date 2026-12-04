
package com.changeradar.cart;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private static final String SERVICE = "cart-service";

    private static final BigDecimal SHIPPING_FEE =
            new BigDecimal("80.00");

    private static final BigDecimal FREE_SHIPPING_THRESHOLD =
            new BigDecimal("1500.00");

    private static final BigDecimal TAX_RATE =
            new BigDecimal("0.05");

    private final RestClient restClient;
    private final String promotionServiceUrl;

    public CartController(
            RestClient.Builder builder,
            @Value("${services.promotion.url:http://localhost:8091}")
            String promotionServiceUrl) {

        this.restClient = builder.build();
        this.promotionServiceUrl = promotionServiceUrl;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "service", SERVICE,
                "status", "UP",
                "description", "Shopping cart and checkout calculation",
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", SERVICE,
                "description", "Shopping cart and checkout calculation",
                "port", 8085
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

    // NEW: Complete checkout calculation
    @PostMapping("/checkout/preview")
    public Map<String, Object> checkoutPreview(
            @RequestBody Map<String, Object> payload) {

        if (payload == null
                || payload.get("couponCode") == null
                || payload.get("cartTotal") == null) {
            throw new IllegalArgumentException(
                    "couponCode and cartTotal are required"
            );
        }

        BigDecimal cartTotal;

        try {
            cartTotal = new BigDecimal(
                    payload.get("cartTotal").toString()
            );
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid cartTotal");
        }

        if (cartTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Cart total must be greater than zero"
            );
        }

        Map<String, Object> promotion = restClient.post()
                .uri(promotionServiceUrl + "/api/promotion/validate")
                .body(payload)
                .retrieve()
                .body(Map.class);

        if (promotion == null) {
            throw new IllegalStateException(
                    "Promotion service returned an empty response"
            );
        }

        boolean eligible = Boolean.TRUE.equals(
                promotion.get("eligible")
        );

        if (!eligible) {
            return Map.of(
                    "service", SERVICE,
                    "checkoutId", UUID.randomUUID().toString(),
                    "eligible", false,
                    "promotion", promotion,
                    "timestamp", Instant.now().toString()
            );
        }

        BigDecimal discount = new BigDecimal(
                promotion.get("discountAmount").toString()
        );

        BigDecimal discountedSubtotal = cartTotal.subtract(discount);

        boolean freeShipping = discountedSubtotal.compareTo(
                FREE_SHIPPING_THRESHOLD
        ) >= 0;

        BigDecimal shipping = freeShipping
                ? BigDecimal.ZERO
                : SHIPPING_FEE;

        BigDecimal tax = discountedSubtotal
                .multiply(TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalTotal = discountedSubtotal
                .add(shipping)
                .add(tax)
                .setScale(2, RoundingMode.HALF_UP);

        return Map.of(
                "service", SERVICE,
                "checkoutId", UUID.randomUUID().toString(),
                "eligible", true,
                "originalSubtotal", cartTotal,
                "discountAmount", discount,
                "discountedSubtotal", discountedSubtotal,
                "freeShipping", freeShipping,
                "shippingAmount", shipping,
                "taxRate", 5,
                "taxAmount", tax,
                "finalPayableAmount", finalTotal,
                "promotion", promotion,
                "timestamp", Instant.now().toString()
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
