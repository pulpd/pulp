package dev.pulpd.pulp.impl.scheduler.task;

import dev.pulpd.pulp.impl.test.UnitTestIgnored;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Hands out task ids, starting at 1 and going back to 1 after the largest int.
 */
public final class TaskIds {

    private final AtomicInteger next;

    /**
     * Creates a generator whose first id is 1.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public TaskIds() {
        this(new AtomicInteger(1));
    }

    /**
     * Creates a generator that counts with the given counter.
     *
     * @param next holds the next id to hand out
     */
    TaskIds(AtomicInteger next) {
        this.next = next;
    }

    /**
     * Gives out the next id.
     *
     * <p>Safe to call from any thread.
     *
     * @return a positive id
     */
    public int next() {
        return this.next.getAndUpdate(id -> id == Integer.MAX_VALUE ? 1 : id + 1);
    }
}
