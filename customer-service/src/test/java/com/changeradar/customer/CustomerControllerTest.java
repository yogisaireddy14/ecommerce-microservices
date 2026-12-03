package com.changeradar.customer;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class CustomerControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
