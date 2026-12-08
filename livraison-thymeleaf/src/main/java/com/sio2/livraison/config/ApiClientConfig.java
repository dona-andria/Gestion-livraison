package com.sio2.livraison.config;

import com.sio2.livraison.security.SessionUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class ApiClientConfig {

    /**
     * Client HTTP vers l'API. Il ajoute automatiquement le jeton de l'utilisateur connecté
     * (stocké dans sa session) à chaque appel.
     */
    @Bean
    RestClient livraisonRestClient(@Value("${livraison.api.url}") String url) {
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(15));

        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .requestInterceptor((request, body, execution) -> {
                    RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
                    if (attrs != null) {
                        Object o = attrs.getAttribute(SessionUser.CLE, RequestAttributes.SCOPE_SESSION);
                        if (o instanceof SessionUser u) {
                            request.getHeaders().setBearerAuth(u.getToken());
                        }
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
