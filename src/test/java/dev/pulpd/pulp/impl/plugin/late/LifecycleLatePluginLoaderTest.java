package dev.pulpd.pulp.impl.plugin.late;

import com.google.common.jimfs.Configuration;
import com.google.common.jimfs.Jimfs;
import dev.pulpd.pulp.impl.plugin.declaration.PluginDeclarations;
import dev.pulpd.pulp.impl.plugin.dependency.Dependency;
import dev.pulpd.pulp.impl.plugin.dependency.DependencyPosition;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.descriptor.Descriptor;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorKind;
import dev.pulpd.pulp.impl.plugin.descriptor.DescriptorReader;
import dev.pulpd.pulp.impl.plugin.late.plan.LoadPlanner;
import dev.pulpd.pulp.impl.plugin.late.read.CandidateReader;
import dev.pulpd.pulp.impl.plugin.lifecycle.PluginLifecycle;
import dev.pulpd.pulp.impl.plugin.scan.CandidateScanner;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.factory.CandidateScannerFactory;
import dev.pulpd.pulp.impl.plugin.scan.fixture.PluginCandidates;
import dev.pulpd.pulp.impl.plugin.source.PluginSource;
import dev.pulpd.pulp.impl.plugin.source.check.JarCheck;
import dev.pulpd.pulp.impl.plugin.source.factory.FileSourceFactory;
import dev.pulpd.pulp.impl.plugin.source.factory.FolderSourceFactory;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LifecycleLatePluginLoaderTest {

    @Mock
    private PluginLifecycle lifecycle;

    @Mock
    private LoadPlanner planner;

    @Mock
    private CandidateReader reader;

    @Mock
    private PluginDeclarations declarations;

    @Mock
    private JarCheck jars;

    @Mock
    private FolderSourceFactory folders;

    @Mock
    private FileSourceFactory files;

    @Mock
    private CandidateScannerFactory scanners;

    @Mock
    private PluginSource source;

    @Mock
    private CandidateScanner scanner;

    @Mock
    private Logger logger;

    @Mock
    JavaPlugin plugin;

    private FileSystem fs;
    private LifecycleLatePluginLoader loader;

    @BeforeEach
    void setUp() {
        this.fs = Jimfs.newFileSystem(Configuration.unix());
        this.loader = new LifecycleLatePluginLoader(this.lifecycle, this.planner, this.reader, this.declarations,
                this.jars, this.folders, this.files, this.scanners, this.logger);
    }

    @AfterEach
    void tearDown() throws IOException {
        this.fs.close();
    }

    private Path jar() {
        Path jar = this.fs.getPath("/demo.jar");
        when(this.jars.isJar(jar)).thenReturn(true);
        return jar;
    }

    private void found(PluginCandidate... candidates) throws IOException {
        when(this.files.create(List.of(), this.logger)).thenReturn(this.source);
        when(this.scanners.create(this.source)).thenReturn(this.scanner);
        when(this.scanner.scan()).thenReturn(List.of(candidates));
    }

    private void planned(List<PluginCandidate> incoming, SortResult result) {
        when(this.planner.plan(eq(incoming), eq(List.of()), any())).thenReturn(result);
    }

    @Test
    void returnsNullForAFileThatIsNotAJar() throws Exception {
        Path text = this.fs.getPath("/nodes.txt");
        when(this.jars.isJar(text)).thenReturn(false);

        JavaPlugin loaded = this.loader.load(text);

        assertNull(loaded);
    }

    @Test
    void loadsThePluginInAJar() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate();
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.load(demo)).thenReturn(this.plugin);

        JavaPlugin loaded = this.loader.load(jar);

        assertSame(this.plugin, loaded);
    }

    @Test
    void rejectsAJarWhoseRequiredPluginIsMissing() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of("Vault"));

        assertThrows(UnknownDependencyException.class, () -> this.loader.load(jar));

        verify(demo.archive()).close();
    }

    @Test
    void rejectsAJarThatThePlanRefuses() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(), List.of(new LoadFailure("Demo", "taken"))));

        assertThrows(InvalidPluginException.class, () -> this.loader.load(jar));

        verify(demo.archive()).close();
    }

    @Test
    void wrapsAnErrorFromConstructingThePlugin() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        LinkageError failure = new LinkageError("old");
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.load(demo)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class, () -> this.loader.load(jar));

        assertSame(failure, thrown.getCause());
    }

    @Test
    void refusesAFolderThatDoesNotExist() {
        Path missing = this.fs.getPath("/nowhere");

        assertThrows(IllegalArgumentException.class, () -> this.loader.loadFolder(missing));
    }

    @Test
    void loadsTheJarsOfAFolder() throws Exception {
        Path folder = Files.createDirectory(this.fs.getPath("/more"));
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        when(this.folders.create(folder, this.logger)).thenReturn(this.source);
        when(this.scanners.create(this.source)).thenReturn(this.scanner);
        when(this.scanner.scan()).thenReturn(List.of(demo));
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.isKnown("Demo")).thenReturn(false);
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        when(this.lifecycle.load(demo)).thenReturn(this.plugin);

        List<JavaPlugin> loaded = this.loader.loadFolder(folder);

        assertEquals(List.of(this.plugin), loaded);
    }

    @Test
    void closesAndLogsAPluginThePlanRefuses() throws Exception {
        PluginCandidate demo = PluginCandidates.candidate();
        found(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(), List.of(new LoadFailure("Demo", "taken"))));

        this.loader.loadFiles(List.of());

        verify(demo.archive()).close();
        verify(this.logger).error("Could not load {}: {}", "Demo", "taken");
    }

    @Test
    void skipsAPluginWhoseRequirementFailedToLoad() throws Exception {
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        found(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.isKnown("Demo")).thenReturn(false);
        when(this.planner.missing(demo, List.of())).thenReturn(List.of("Vault"));

        List<JavaPlugin> loaded = this.loader.loadFiles(List.of());

        assertEquals(List.of(), loaded);
        verify(demo.archive()).close();
    }

    @Test
    void carriesOnAfterAPluginThatCannotBeConstructed() throws Exception {
        PluginCandidate bad = PluginCandidates.candidate("Bad");
        PluginCandidate good = PluginCandidates.candidate("Good");
        found(bad, good);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(bad, good), new SortResult(List.of(bad, good), List.of()));
        when(this.lifecycle.isKnown("Bad")).thenReturn(false);
        when(this.lifecycle.isKnown("Good")).thenReturn(false);
        when(this.planner.missing(any(), eq(List.of()))).thenReturn(List.of());
        when(this.lifecycle.load(bad)).thenThrow(new InvalidPluginException("broken"));
        when(this.lifecycle.load(good)).thenReturn(this.plugin);

        List<JavaPlugin> loaded = this.loader.loadFiles(List.of());

        assertEquals(List.of(this.plugin), loaded);
    }

    @Test
    void loadsNothingWhenTheFilesCannotBeRead() throws Exception {
        IOException failure = new IOException("disk");
        when(this.files.create(List.of(), this.logger)).thenReturn(this.source);
        when(this.scanners.create(this.source)).thenReturn(this.scanner);
        when(this.scanner.scan()).thenThrow(failure);

        List<JavaPlugin> loaded = this.loader.loadFiles(List.of());

        assertEquals(List.of(), loaded);
        verify(this.logger).error("Could not look for plugins", failure);
    }

    private void refusedWhenKnown(PluginCandidate demo) {
        SortResult refused = new SortResult(List.of(), List.of(new LoadFailure("Demo", "taken")));
        SortResult accepted = new SortResult(List.of(demo), List.of());
        when(this.planner.plan(eq(List.of(demo)), eq(List.of()), any())).thenAnswer(call -> {
            Predicate<String> known = call.getArgument(2);
            return known.test("Demo") ? refused : accepted;
        });
        when(this.lifecycle.isKnown("Demo")).thenReturn(true);
    }

    @Test
    void tellsThePlanWhichNamesAreTakenWhenLoadingOneJar() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        refusedWhenKnown(demo);

        assertThrows(InvalidPluginException.class, () -> this.loader.load(jar));

        verify(demo.archive()).close();
    }

    @Test
    void tellsThePlanWhichNamesAreTakenWhenLoadingSeveral() throws Exception {
        PluginCandidate demo = PluginCandidates.candidate();
        found(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        refusedWhenKnown(demo);

        this.loader.loadFiles(List.of());

        verify(this.logger).error("Could not load {}: {}", "Demo", "taken");
    }

    @Test
    void skipsAndClosesAPluginLoadedWhileTheBatchWasLoading() throws Exception {
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        found(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.isKnown("Demo")).thenReturn(true);

        List<JavaPlugin> loaded = this.loader.loadFiles(List.of());

        assertEquals(List.of(), loaded);
        verify(demo.archive()).close();
    }

    @Test
    void reportsAnyErrorThePluginThrowsWhileLoadingOneJar() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        AssertionError failure = new AssertionError("onLoad");
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.load(demo)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class, () -> this.loader.load(jar));

        assertSame(failure, thrown.getCause());
    }


    @Test
    void carriesOnAfterAPluginThatThrowsAnError() throws Exception {
        PluginCandidate bad = PluginCandidates.candidate("Bad");
        PluginCandidate good = PluginCandidates.candidate("Good");
        found(bad, good);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(bad, good), new SortResult(List.of(bad, good), List.of()));
        when(this.lifecycle.isKnown("Bad")).thenReturn(false);
        when(this.lifecycle.isKnown("Good")).thenReturn(false);
        when(this.planner.missing(any(), eq(List.of()))).thenReturn(List.of());
        when(this.lifecycle.load(bad)).thenThrow(new AssertionError("onLoad"));
        when(this.lifecycle.load(good)).thenReturn(this.plugin);

        List<JavaPlugin> loaded = this.loader.loadFiles(List.of());

        assertEquals(List.of(this.plugin), loaded);
    }

    @Test
    void warnsWhenARefusedJarCannotBeClosed() throws Exception {
        PluginCandidate demo = PluginCandidates.candidate("Demo");
        IOException failure = new IOException("busy");
        found(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(), List.of()));
        doThrow(failure).when(demo.archive()).close();

        this.loader.loadFiles(List.of());

        verify(this.logger).warn("Could not close the jar of {}", "Demo", failure);
    }

    @Test
    void passesOnAnInvalidPluginFromLoadingOneJar() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate();
        InvalidPluginException failure = new InvalidPluginException("broken");
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.load(demo)).thenThrow(failure);

        InvalidPluginException thrown = assertThrows(InvalidPluginException.class, () -> this.loader.load(jar));

        assertSame(failure, thrown);
    }

    @Test
    void declaresTheJarsPluginBeforeLoadingIt() throws Exception {
        Path jar = jar();
        PluginCandidate demo = PluginCandidates.candidate();
        when(this.reader.read(jar)).thenReturn(demo);
        when(this.lifecycle.live()).thenReturn(List.of());
        when(this.planner.missing(demo, List.of())).thenReturn(List.of());
        planned(List.of(demo), new SortResult(List.of(demo), List.of()));
        when(this.lifecycle.load(demo)).thenReturn(this.plugin);

        this.loader.load(jar);

        InOrder order = inOrder(this.declarations, this.lifecycle);
        order.verify(this.declarations).declare(List.of(demo));
        order.verify(this.lifecycle).load(demo);
    }

    @Test
    void declaresEveryPlannedPluginBeforeTheFirstOneLoads() throws Exception {
        PluginCandidate first = PluginCandidates.candidate("First");
        PluginCandidate second = PluginCandidates.candidate("Second");
        found(first, second);
        when(this.lifecycle.live()).thenReturn(List.of());
        planned(List.of(first, second), new SortResult(List.of(first, second), List.of()));
        when(this.lifecycle.isKnown("First")).thenReturn(false);
        when(this.lifecycle.isKnown("Second")).thenReturn(false);
        when(this.planner.missing(any(), eq(List.of()))).thenReturn(List.of());
        when(this.lifecycle.load(first)).thenReturn(this.plugin);
        when(this.lifecycle.load(second)).thenReturn(this.plugin);

        this.loader.loadFiles(List.of());

        InOrder order = inOrder(this.declarations, this.lifecycle);
        order.verify(this.declarations).declare(List.of(first, second));
        order.verify(this.lifecycle).load(first);
    }
}
