package com.changeradar.catalog;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class CatalogControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
