package dev.pulpd.pulp.impl.event.thread;

/**
 * Tells which thread is the server's main thread.
 */
public interface ServerThread {

    /**
     * Tells whether the calling thread is the server's main thread.
     *
     * @return true on the main thread
     */
    boolean isPrimary();

    /**
     * Tells whether the server is shutting down, when events may be fired from any thread.
     *
     * @return true once the server has started to stop
     */
    boolean isStopping();
}
