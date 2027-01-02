package dev.pulpd.pulp.impl.plugin.late;

import dev.pulpd.pulp.impl.plugin.declaration.PluginDeclarations;
import dev.pulpd.pulp.impl.plugin.dependency.LoadFailure;
import dev.pulpd.pulp.impl.plugin.dependency.order.SortResult;
import dev.pulpd.pulp.impl.plugin.late.plan.LoadPlanner;
import dev.pulpd.pulp.impl.plugin.late.read.CandidateReader;
import dev.pulpd.pulp.impl.plugin.lifecycle.PluginLifecycle;
import dev.pulpd.pulp.impl.plugin.scan.PluginCandidate;
import dev.pulpd.pulp.impl.plugin.scan.factory.CandidateScannerFactory;
import dev.pulpd.pulp.impl.plugin.source.DirectoryPluginSource;
import dev.pulpd.pulp.impl.plugin.source.ListPluginSource;
import dev.pulpd.pulp.impl.plugin.source.PluginSource;
import dev.pulpd.pulp.impl.plugin.source.check.JarCheck;
import dev.pulpd.pulp.impl.plugin.source.check.NamedJarCheck;
import dev.pulpd.pulp.impl.plugin.source.factory.FileSourceFactory;
import dev.pulpd.pulp.impl.plugin.source.factory.FolderSourceFactory;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads late plugins into the lifecycle, after checking that their names are free and their
 * dependencies are live.
 *
 * <p>The archive of every plugin that is not loaded is closed.
 */
public final class LifecycleLatePluginLoader implements LatePluginLoader {

    private final PluginLifecycle lifecycle;
    private final LoadPlanner planner;
    private final CandidateReader reader;
    private final PluginDeclarations declarations;
    private final JarCheck jars;
    private final FolderSourceFactory folders;
    private final FileSourceFactory files;
    private final CandidateScannerFactory scanners;
    private final Logger logger;

    /**
     * Creates a loader that opens jars from disk.
     *
     * @param lifecycle loads plugins and knows the loaded ones
     * @param planner decides what can be loaded and in what order
     * @param reader reads a single jar
     * @param declarations records what each plugin accepted for loading declares
     * @param scanners creates the scanner that reads the jars of a source
     * @param logger where plugins that cannot be loaded are reported
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public LifecycleLatePluginLoader(PluginLifecycle lifecycle, LoadPlanner planner, CandidateReader reader,
                                     PluginDeclarations declarations, CandidateScannerFactory scanners, Logger logger) {
        this(lifecycle, planner, reader, declarations, new NamedJarCheck(), DirectoryPluginSource::new,
                ListPluginSource::new, scanners, logger);
    }

    /**
     * Creates a loader with every dependency injected.
     *
     * @param lifecycle loads plugins and knows the loaded ones
     * @param planner decides what can be loaded and in what order
     * @param reader reads a single jar
     * @param declarations records what each plugin accepted for loading declares
     * @param jars tells which files are jars
     * @param folders creates the source for a folder
     * @param files creates the source for a list of files
     * @param scanners creates the scanner that reads the jars of a source
     * @param logger where plugins that cannot be loaded are reported
     */
    LifecycleLatePluginLoader(PluginLifecycle lifecycle, LoadPlanner planner, CandidateReader reader,
                              PluginDeclarations declarations, JarCheck jars, FolderSourceFactory folders,
                              FileSourceFactory files, CandidateScannerFactory scanners, Logger logger) {
        this.lifecycle = lifecycle;
        this.planner = planner;
        this.reader = reader;
        this.declarations = declarations;
        this.jars = jars;
        this.folders = folders;
        this.files = files;
        this.scanners = scanners;
        this.logger = logger;
    }

    @Override
    public @Nullable JavaPlugin load(Path jar) throws InvalidPluginException, InvalidDescriptionException {
        if (!this.jars.isJar(jar)) return null;
        PluginCandidate candidate = this.reader.read(jar);
        boolean loaded = false;
        try {
            check(candidate);
            this.declarations.declare(List.of(candidate));
            JavaPlugin plugin = construct(candidate);
            loaded = true;
            return plugin;
        } finally {
            if (!loaded) close(candidate);
        }
    }

    @Override
    public List<JavaPlugin> loadFolder(Path folder) {
        if (!Files.isDirectory(folder)) throw new IllegalArgumentException(folder + " is not a folder");
        return loadAll(this.folders.create(folder, this.logger));
    }

    @Override
    public List<JavaPlugin> loadFiles(List<Path> files) {
        return loadAll(this.files.create(files, this.logger));
    }

    private void check(PluginCandidate candidate) throws InvalidPluginException {
        List<String> missing = this.planner.missing(candidate, this.lifecycle.live());
        if (!missing.isEmpty())
            throw new UnknownDependencyException(candidate.name() + " requires " + String.join(", ", missing));
        SortResult plan = this.planner.plan(List.of(candidate), this.lifecycle.live(), this.lifecycle::isKnown);
        if (!plan.failures().isEmpty())
            throw new InvalidPluginException("Could not load " + candidate.name() + ": "
                    + plan.failures().getFirst().reason());
    }

    private JavaPlugin construct(PluginCandidate candidate) throws InvalidPluginException {
        try {
            return this.lifecycle.load(candidate);
        } catch (InvalidPluginException e) {
            throw e;
        } catch (Throwable t) {
            throw new InvalidPluginException("Could not load " + candidate.name(), t);
        }
    }

    private List<JavaPlugin> loadAll(PluginSource source) {
        List<PluginCandidate> found;
        try {
            found = this.scanners.create(source).scan();
        } catch (IOException e) {
            this.logger.error("Could not look for plugins", e);
            return List.of();
        }
        SortResult plan = this.planner.plan(found, this.lifecycle.live(), this.lifecycle::isKnown);
        for (LoadFailure failure : plan.failures())
            this.logger.error("Could not load {}: {}", failure.plugin(), failure.reason());
        found.stream().filter(candidate -> !plan.order().contains(candidate)).forEach(this::close);
        this.declarations.declare(plan.order().stream()
                .filter(candidate -> !this.lifecycle.isKnown(candidate.name()))
                .toList());
        List<JavaPlugin> loaded = new ArrayList<>();
        for (PluginCandidate candidate : plan.order())
            loadPlanned(candidate, loaded);
        return List.copyOf(loaded);
    }

    private void loadPlanned(PluginCandidate candidate, List<JavaPlugin> loaded) {
        if (this.lifecycle.isKnown(candidate.name())) {
            close(candidate);
            return;
        }
        List<String> missing = this.planner.missing(candidate, this.lifecycle.live());
        if (!missing.isEmpty()) {
            this.logger.error("Could not load {}: it requires {}, which could not be loaded", candidate.name(),
                    String.join(", ", missing));
            close(candidate);
            return;
        }
        try {
            loaded.add(this.lifecycle.load(candidate));
        } catch (Throwable t) {
            this.logger.error("Could not load {}", candidate.name(), t);
            close(candidate);
        }
    }

    private void close(PluginCandidate candidate) {
        try {
            candidate.archive().close();
        } catch (IOException e) {
            this.logger.warn("Could not close the jar of {}", candidate.name(), e);
        }
    }
}
