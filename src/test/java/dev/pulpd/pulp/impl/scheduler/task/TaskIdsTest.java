package dev.pulpd.pulp.impl.scheduler.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskIdsTest {

    private TaskIds ids;

    @BeforeEach
    void setUp() {
        this.ids = new TaskIds();
    }

    @Test
    void firstIdIsOne() {
        int id = this.ids.next();

        assertEquals(1, id);
    }

    @Test
    void nextIdCountsUp() {
        this.ids.next();

        int id = this.ids.next();

        assertEquals(2, id);
    }

    @Test
    void idsStartAgainAfterTheLargestInt() {
        AtomicInteger counter = new AtomicInteger(Integer.MAX_VALUE);
        TaskIds last = new TaskIds(counter);

        last.next();

        assertEquals(1, counter.get());
    }
}
