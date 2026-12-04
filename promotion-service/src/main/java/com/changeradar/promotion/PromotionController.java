
package com.changeradar.promotion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotion")
public class PromotionController {

    private static final String SERVICE = "promotion-service";
    private static final String DESCRIPTION = "Coupons and promotional rules";

    private static final String VALID_COUPON = "SAVE10";
    private static final BigDecimal MINIMUM_CART_VALUE =
            new BigDecimal("500.00");
    private static final BigDecimal DISCOUNT_RATE =
            new BigDecimal("0.10");
    private static final BigDecimal MAX_DISCOUNT =
            new BigDecimal("200.00");

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "service", SERVICE,
                "status", "UP",
                "description", DESCRIPTION,
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", SERVICE,
                "description", DESCRIPTION,
                "port", 8091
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

    // NEW FEATURE: Coupon validation and discount calculation
    @PostMapping("/validate")
    public Map<String, Object> validateCoupon(
            @RequestBody Map<String, Object> payload) {

        if (payload == null || payload.get("couponCode") == null
                || payload.get("cartTotal") == null) {
            throw new IllegalArgumentException(
                    "couponCode and cartTotal are required"
            );
        }

        String couponCode = payload.get("couponCode")
                .toString().trim().toUpperCase();

        BigDecimal cartTotal;

        try {
            cartTotal = new BigDecimal(
                    payload.get("cartTotal").toString()
            );
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid cartTotal value"
            );
        }

        if (cartTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Cart total must be greater than zero"
            );
        }

        if (!VALID_COUPON.equals(couponCode)) {
            return Map.of(
                    "service", SERVICE,
                    "couponCode", couponCode,
                    "eligible", false,
                    "reason", "Invalid coupon code",
                    "timestamp", Instant.now().toString()
            );
        }

        if (cartTotal.compareTo(MINIMUM_CART_VALUE) < 0) {
            return Map.of(
                    "service", SERVICE,
                    "couponCode", couponCode,
                    "eligible", false,
                    "reason", "Minimum cart value is 500",
                    "minimumCartValue", MINIMUM_CART_VALUE,
                    "timestamp", Instant.now().toString()
            );
        }

        BigDecimal discount = cartTotal
                .multiply(DISCOUNT_RATE)
                .min(MAX_DISCOUNT)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalTotal = cartTotal
                .subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);

        return Map.of(
                "service", SERVICE,
                "couponCode", couponCode,
                "eligible", true,
                "cartTotal", cartTotal,
                "discountPercentage", 10,
                "discountAmount", discount,
                "finalTotal", finalTotal,
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/failure")
    public Map<String, Object> failure() {
        throw new IllegalStateException(
                "Intentional ChangeRadar test failure from " + SERVICE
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
}
