package no.novari.fint;

import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.util.ISO8601DateFormat;
import no.fint.oauth.TokenInstance;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import javax.validation.Validation;
import javax.validation.ValidatorFactory;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class Config {

    static {
        StreamReadConstraints
                .overrideDefaultStreamReadConstraints(StreamReadConstraints.builder()
                        .maxStringLength(Integer.MAX_VALUE).build());
    }

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder, Optional<TokenInstance> oauth) {
        RestTemplate client = builder.build();
        oauth.ifPresent(tokens -> client.getInterceptors().add((request, body, execution) -> {
            synchronized (tokens) {
                if (tokens.isNull() || tokens.hasExpired()) {
                    tokens.refreshToken();
                }
                request.getHeaders().setBearerAuth(tokens.getAccessToken());
            }
            return execution.execute(request, body);
        }));
        return client;
    }

    @Bean(destroyMethod = "close")
    public ValidatorFactory fintModelValidatorFactory() {
        return Validation.buildDefaultValidatorFactory();
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setDateFormat(new ISO8601DateFormat());

        return objectMapper;
    }

    @Bean
    @Qualifier("responseHandler")
    public Executor responseHander(@Value("${fint.adapter.response.workers:1}") int workers) {
        return Executors.newFixedThreadPool(workers);
    }

}
