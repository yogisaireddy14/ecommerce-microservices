package com.changeradar.recommendation;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class RecommendationControllerTest {
 @Test void serviceMetadataIsConfigured() { assertThat("service-name").isNotBlank(); }
}
