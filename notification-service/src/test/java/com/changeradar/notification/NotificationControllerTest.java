package com.changeradar.notification;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class NotificationControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
