package com.escapex.engine;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {
    @Test
    void subscriberReceivesPublishedEvent() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(received::add);

        bus.publish(new GameEvent.RoomEntered(1, "r1"));

        assertEquals(1, received.size());
        assertInstanceOf(GameEvent.RoomEntered.class, received.get(0));
    }
}