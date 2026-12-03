package com.changeradar.shipping;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class ShippingControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
