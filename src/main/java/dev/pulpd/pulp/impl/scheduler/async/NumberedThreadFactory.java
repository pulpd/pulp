package dev.pulpd.pulp.impl.scheduler.async;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Makes daemon threads named {@code <prefix>1}, {@code <prefix>2} and so on.
 *
 * @apiNote The threads are daemons so a forgotten pool cannot keep the JVM alive.
 */
public final class NumberedThreadFactory implements ThreadFactory {

    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger();

    /**
     * Creates a factory.
     *
     * @param prefix the start of every thread name, such as {@code "Craft Scheduler Thread - "}
     */
    public NumberedThreadFactory(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public Thread newThread(Runnable job) {
        Thread thread = new Thread(job, this.prefix + this.counter.incrementAndGet());
        thread.setDaemon(true);
        return thread;
    }
}
