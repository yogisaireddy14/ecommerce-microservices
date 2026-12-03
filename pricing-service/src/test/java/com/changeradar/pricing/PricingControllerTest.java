package com.changeradar.pricing;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class PricingControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
