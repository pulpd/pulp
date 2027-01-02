package dev.pulpd.pulp.impl.event.thread;

import org.bukkit.event.Event;

/**
 * Keeps asynchronous events off the server's main thread and synchronous events on it. While the
 * server is stopping, synchronous events may be fired from any thread.
 */
public final class ServerThreadEventCheck implements EventThreadCheck {

    private final ServerThread thread;

    /**
     * Creates a check.
     *
     * @param thread tells which thread is the main thread
     */
    public ServerThreadEventCheck(ServerThread thread) {
        this.thread = thread;
    }

    @Override
    public void check(Event event) throws IllegalStateException {
        boolean primary = this.thread.isPrimary();
        if (event.isAsynchronous() && primary)
            throw new IllegalStateException(event.getEventName() + " may only be triggered asynchronously");
        if (!event.isAsynchronous() && !primary && !this.thread.isStopping())
            throw new IllegalStateException(event.getEventName() + " may only be triggered synchronously");
    }
}
