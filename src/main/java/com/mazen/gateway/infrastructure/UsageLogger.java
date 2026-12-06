package com.mazen.gateway.infrastructure;

import com.mazen.gateway.domain.usage.UsageEvent;
import com.mazen.gateway.domain.usage.UsageListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UsageLogger implements UsageListener {

    private static final Logger log = LoggerFactory.getLogger(UsageLogger.class);

    @Override
    public void onUsage(UsageEvent event) {
        log.info("usage key={} model={} tokens={} cost={} cached={} fallbackUsed={}",
                event.apiKey(), event.result().model(), event.result().totalTokens(),
                event.result().cost(), event.result().cached(), event.result().fallbackUsed());
    }
}
