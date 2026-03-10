package com.group1.platform.logging;

import org.slf4j.MDC;

public class CorrelationIdUtil {

    public static String getRequestId() {
        return MDC.get(LoggingConstants.MDC_REQUEST_ID_KEY);
    }

}
