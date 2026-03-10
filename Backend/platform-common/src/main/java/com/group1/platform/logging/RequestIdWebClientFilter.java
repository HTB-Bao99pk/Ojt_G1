package com.group1.platform.logging;

import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

public class RequestIdWebClientFilter {

    public static ExchangeFilterFunction propagateRequestId() {

        return (request, next) -> {

            String requestId = CorrelationIdUtil.getRequestId();

            if (requestId == null) {
                return next.exchange(request);
            }

            ClientRequest newRequest = ClientRequest.from(request)
                    .header(LoggingConstants.REQUEST_ID_HEADER, requestId)
                    .build();

            return next.exchange(newRequest);
        };
    }
}