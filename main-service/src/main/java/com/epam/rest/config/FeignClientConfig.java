package com.epam.rest.config;

import com.epam.rest.security.JwtService;
import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Applied only to Feign clients that reference it (see @FeignClient(configuration = ...)).
 * Propagates the transactionId and an Authorization Bearer token to downstream
 * microservice calls, so the same operation can be traced end-to-end.
 */
public class FeignClientConfig {

    @Bean
    public RequestInterceptor headerPropagationInterceptor(JwtService jwtService) {
        return template -> {
            String transactionId = MDC.get("transactionId");
            if (transactionId != null) {
                template.header("X-Transaction-Id", transactionId);
            }

            String incomingAuth = currentRequestAuthHeader();
            if (incomingAuth != null) {
                template.header("Authorization", incomingAuth);
            } else {
                template.header("Authorization", "Bearer " + jwtService.generateServiceToken());
            }
        };
    }

    private String currentRequestAuthHeader() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        return attrs.getRequest().getHeader("Authorization");
    }
}
