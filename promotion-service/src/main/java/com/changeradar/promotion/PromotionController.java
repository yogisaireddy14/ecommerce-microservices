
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

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "service", SERVICE,
                "status", "UP",
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", SERVICE,
                "description", "Dynamic coupon and promotion engine",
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

    // NEW: Dynamic coupon engine
    @PostMapping("/validate")
    public Map<String, Object> validateCoupon(
            @RequestBody Map<String, Object> payload) {

        if (payload == null
                || payload.get("couponCode") == null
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
            throw new IllegalArgumentException("Invalid cartTotal");
        }

        if (cartTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Cart total must be greater than zero"
            );
        }

        BigDecimal minimum;
        BigDecimal rate;
        BigDecimal maximumDiscount;

        switch (couponCode) {
            case "SAVE10" -> {
                minimum = new BigDecimal("500.00");
                rate = new BigDecimal("0.10");
                maximumDiscount = new BigDecimal("200.00");
            }
            case "SAVE15" -> {
                minimum = new BigDecimal("1500.00");
                rate = new BigDecimal("0.15");
                maximumDiscount = new BigDecimal("300.00");
            }
            default -> {
                return Map.of(
                        "service", SERVICE,
                        "couponCode", couponCode,
                        "eligible", false,
                        "reason", "Coupon code is invalid",
                        "timestamp", Instant.now().toString()
                );
            }
        }

        if (cartTotal.compareTo(minimum) < 0) {
            return Map.of(
                    "service", SERVICE,
                    "couponCode", couponCode,
                    "eligible", false,
                    "reason", "Minimum purchase requirement not met",
                    "minimumCartValue", minimum,
                    "timestamp", Instant.now().toString()
            );
        }

        BigDecimal discount = cartTotal
                .multiply(rate)
                .min(maximumDiscount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal discountedTotal = cartTotal
                .subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);

        return Map.of(
                "service", SERVICE,
                "promotionId", UUID.randomUUID().toString(),
                "couponCode", couponCode,
                "eligible", true,
                "originalTotal", cartTotal,
                "discountPercentage", rate.multiply(
                        new BigDecimal("100")
                ),
                "discountAmount", discount,
                "discountedTotal", discountedTotal,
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
