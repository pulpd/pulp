package dev.pulpd.pulp.impl.scheduler.task;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * One scheduled job, with what to run, who owns it and when it runs next.
 *
 * <p>Tasks are ordered by the tick they run on, then by id so that tasks run together in the order
 * they were made.
 *
 * @apiNote {@link #nextRun()} and {@link #advance(long)} belong to the thread that ticks the
 *          scheduler; {@link #cancel()} may be called from any thread.
 */
public final class PulpTask implements BukkitTask, Comparable<PulpTask> {

    /**
     * The period of a task that runs once.
     */
    public static final long NO_REPEATING = -1L;

    private final int id;
    private final Plugin plugin;
    private final Consumer<? super BukkitTask> job;
    private final boolean sync;
    private final long period;
    private final Consumer<PulpTask> onCancel;
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private volatile long nextRun;

    /**
     * Creates a task.
     *
     * @param id the id plugins know the task by
     * @param plugin the owning plugin
     * @param job what to run, handed this task so it can cancel itself
     * @param sync true if it runs on the main thread
     * @param nextRun the tick of its first run
     * @param period ticks between runs, or {@link #NO_REPEATING}
     * @param onCancel told once when the task is cancelled so the queue can forget it
     */
    public PulpTask(int id, Plugin plugin, Consumer<? super BukkitTask> job, boolean sync, long nextRun, long period,
                    Consumer<PulpTask> onCancel) {
        this.id = id;
        this.plugin = plugin;
        this.job = job;
        this.sync = sync;
        this.nextRun = nextRun;
        this.period = period;
        this.onCancel = onCancel;
    }

    @Override
    public int getTaskId() {
        return this.id;
    }

    @Override
    public Plugin getOwner() {
        return this.plugin;
    }

    @Override
    public boolean isSync() {
        return this.sync;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled.get();
    }

    @Override
    public void cancel() {
        if (this.cancelled.compareAndSet(false, true)) this.onCancel.accept(this);
    }

    /**
     * Runs the job once, handing it this task.
     */
    public void run() {
        this.job.accept(this);
    }

    /**
     * Tells the tick this task runs on next.
     *
     * @return the tick number
     */
    public long nextRun() {
        return this.nextRun;
    }

    /**
     * Tells whether the task runs again after each run.
     *
     * @return true for a repeating task
     */
    public boolean repeats() {
        return this.period > 0;
    }

    /**
     * Moves the next run one period after the given tick.
     *
     * @param tick the tick the task just ran on
     */
    public void advance(long tick) {
        this.nextRun = tick + this.period;
    }

    @Override
    public int compareTo(PulpTask other) {
        int byTick = Long.compare(this.nextRun, other.nextRun);
        return byTick != 0 ? byTick : Integer.compare(this.id, other.id);
    }
}
