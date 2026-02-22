package co.istad.onesignal.config;

import com.onesignal.client.ApiClient;
import com.onesignal.client.api.DefaultApi;
import com.onesignal.client.auth.HttpBearerAuth;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OneSignalClientConfig {

    @Bean
    @ConditionalOnExpression("T(org.springframework.util.StringUtils).hasText('${onesignal.rest-api-key:}')")
    public DefaultApi defaultApi(org.springframework.core.env.Environment environment){
        String restApiKey = environment.getProperty("onesignal.rest-api-key");
        if (restApiKey == null || restApiKey.isBlank()) {
            throw new IllegalStateException("onesignal.rest-api-key must not be blank when OneSignal client is enabled");
        }
        ApiClient defaultClient = com.onesignal.client.Configuration.getDefaultApiClient();
        HttpBearerAuth restApiAuth = (HttpBearerAuth) defaultClient.getAuthentication("rest_api_key");
        restApiAuth.setBearerToken(restApiKey);
        return new DefaultApi(defaultClient);
    }
}
