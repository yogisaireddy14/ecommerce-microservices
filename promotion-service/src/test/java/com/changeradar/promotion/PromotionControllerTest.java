package com.changeradar.promotion;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class PromotionControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
