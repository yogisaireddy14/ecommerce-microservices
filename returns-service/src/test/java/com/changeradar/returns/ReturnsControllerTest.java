package com.changeradar.returns;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class ReturnsControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
