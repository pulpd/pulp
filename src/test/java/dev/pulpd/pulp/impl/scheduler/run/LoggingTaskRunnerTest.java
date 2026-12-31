package dev.pulpd.pulp.impl.scheduler.run;

import dev.pulpd.pulp.impl.scheduler.task.PulpTask;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoggingTaskRunnerTest {

    @Mock
    private Logger logger;

    @Mock
    private PulpTask task;

    @Mock
    private Plugin plugin;

    @Mock
    private PluginMeta meta;

    private LoggingTaskRunner runner;

    @BeforeEach
    void setUp() {
        this.runner = new LoggingTaskRunner(this.logger);
    }

    @Test
    void runsTheTask() {
        this.runner.run(this.task);

        verify(this.task).run();
    }

    @Test
    void logsNothingWhenItSucceeds() {
        this.runner.run(this.task);

        verifyNoInteractions(this.logger);
    }

    @Test
    void logsAFailureWithTheTaskIdAndPluginName() {
        RuntimeException failure = new RuntimeException("boom");
        when(this.task.getTaskId()).thenReturn(4);
        when(this.task.getOwner()).thenReturn(this.plugin);
        when(this.plugin.getPluginMeta()).thenReturn(this.meta);
        when(this.meta.getDisplayName()).thenReturn("Demo v1");
        doThrow(failure).when(this.task).run();

        this.runner.run(this.task);

        verify(this.logger).error("Task #{} for {} generated an exception", 4, "Demo v1", failure);
    }
}
