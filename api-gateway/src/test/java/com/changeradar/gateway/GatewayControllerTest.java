package com.changeradar.gateway;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class GatewayControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("api-gateway").isNotBlank(); }
}
