package com.mazen.gateway.domain;

import com.mazen.gateway.domain.usage.UsageEvent;
import com.mazen.gateway.domain.usage.UsageListener;
import com.mazen.gateway.domain.usage.UsagePublisher;
import com.mazen.gateway.support.Samples;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UsagePublisherTest {

    @Test
    void publishNotifiesEverySubscriber() {
        UsagePublisher publisher = new UsagePublisher();
        List<UsageEvent> first = new ArrayList<>();
        List<UsageEvent> second = new ArrayList<>();
        UsageListener a = first::add;
        UsageListener b = second::add;
        publisher.subscribe(a);
        publisher.subscribe(b);
        UsageEvent event = new UsageEvent("k", Samples.result());
        publisher.publish(event);
        assertEquals(List.of(event), first);
        assertEquals(List.of(event), second);
    }

    @Test
    void publishWithoutSubscribersDoesNothing() {
        assertDoesNotThrow(() -> new UsagePublisher().publish(new UsageEvent("k", Samples.result())));
    }

    @Test
    void usageEventHoldsKeyAndResult() {
        UsageEvent event = new UsageEvent("k", Samples.result());
        assertEquals("k", event.apiKey());
        assertEquals("m", event.result().model());
    }
}
