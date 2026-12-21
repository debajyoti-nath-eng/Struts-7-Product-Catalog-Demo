package com.example.catalog.web.interceptor;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ActionContext;
import org.apache.struts2.ActionInvocation;
import org.apache.struts2.interceptor.AbstractInterceptor;

/**
 * Custom interceptor: measures how long the action (and the rest of the interceptor stack) took.
 *
 * <p>A {@link org.apache.struts2.interceptor.PreResultListener} runs after the action and before the result
 * renders, so it can still
 * <ul>
 *   <li>set the {@code X-Response-Time} response header, and</li>
 *   <li>put {@code actionTimeMs} on the request, which the page footer shows.</li>
 * </ul>
 * The total time including the result is logged. Declared in {@code struts.xml} as {@code requestTiming}
 * and placed first in the {@code catalogStack}.
 */
public class RequestTimingInterceptor extends AbstractInterceptor {

    private static final Logger LOG = LogManager.getLogger(RequestTimingInterceptor.class);

    /** Request attribute holding the action time in milliseconds. */
    public static final String ATTRIBUTE = "actionTimeMs";

    /** Response header carrying the action time in milliseconds. */
    public static final String HEADER = "X-Response-Time";

    private long slowThresholdMs = 500;

    /** @param slowThresholdMs actions slower than this are logged at WARN (a {@code <param>} in struts.xml) */
    public void setSlowThresholdMs(long slowThresholdMs) {
        this.slowThresholdMs = slowThresholdMs;
    }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        long start = System.nanoTime();
        invocation.addPreResultListener((inv, resultCode) -> {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            ActionContext context = inv.getInvocationContext();
            if (context.getServletRequest() != null) {
                context.getServletRequest().setAttribute(ATTRIBUTE, elapsedMs);
            }
            HttpServletResponse response = context.getServletResponse();
            if (response != null && !response.isCommitted()) {
                response.setHeader(HEADER, elapsedMs + "ms");
            }
        });
        String result = null;
        try {
            result = invocation.invoke();
            return result;
        } finally {
            long totalMs = (System.nanoTime() - start) / 1_000_000;
            String action = invocation.getProxy().getNamespace() + "/" + invocation.getProxy().getActionName();
            if (totalMs > slowThresholdMs) {
                LOG.warn("Slow action {} -> {} in {} ms", action, result, totalMs);
            } else {
                LOG.debug("Action {} -> {} in {} ms", action, result, totalMs);
            }
        }
    }
}
