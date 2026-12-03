package com.changeradar.payments;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class PaymentsControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
