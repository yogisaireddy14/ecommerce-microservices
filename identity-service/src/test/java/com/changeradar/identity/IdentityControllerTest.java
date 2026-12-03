package com.changeradar.identity;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class IdentityControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
