package dev.pulpd.pulp.impl.event.dispatch;

import dev.pulpd.pulp.impl.event.thread.EventThreadCheck;
import org.bukkit.event.Event;
import org.bukkit.plugin.RegisteredListener;

/**
 * Delivers events through the {@code HandlerList} each event class owns.
 *
 * <p>Registrations of plugins that are not enabled are skipped. An event that the caller returns
 * is fired right away, before the next listener is called.
 */
public final class HandlerListEventDispatcher implements EventDispatcher {

    private final EventThreadCheck threadCheck;
    private final ListenerCaller caller;

    /**
     * Creates a dispatcher.
     *
     * @param threadCheck rejects an event fired from the wrong thread
     * @param caller calls each listener
     */
    public HandlerListEventDispatcher(EventThreadCheck threadCheck, ListenerCaller caller) {
        this.threadCheck = threadCheck;
        this.caller = caller;
    }

    @Override
    public void callEvent(Event event) throws IllegalStateException {
        this.threadCheck.check(event);
        for (RegisteredListener registration : event.getHandlers().getRegisteredListeners())
            if (registration.getPlugin().isEnabled())
                this.caller.call(event, registration).ifPresent(this::callEvent);
    }
}
