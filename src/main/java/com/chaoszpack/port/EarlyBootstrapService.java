package com.chaoszpack.port;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.NamedPath;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicBoolean;
import org.objectweb.asm.Type;

/**
 * Runs ChaosZPack profile/config installation and fml.toml single-threading
 * during ModLauncher bootstrap before NeoForge reads fml.toml or constructs mods.
 */
public class EarlyBootstrapService implements ILaunchPluginService {
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    @Override
    public String name() {
        return "chaoszpack_bootstrap";
    }

    @Override
    public EnumSet<Phase> handlesClass(Type classType, boolean isEmpty) {
        return EnumSet.noneOf(Phase.class);
    }

    @Override
    public void initializeLaunch(ITransformerLoader transformerLoader, NamedPath[] specialPaths) {
        if (!INITIALIZED.compareAndSet(false, true)) {
            return;
        }
        Path gameDir = resolveGameDir();
        SetupProfileInstaller.installIfNeeded(gameDir);
    }

    private static Path resolveGameDir() {
        try {
            if (Launcher.INSTANCE != null && Launcher.INSTANCE.environment() != null) {
                return Launcher.INSTANCE.environment()
                        .getProperty(IEnvironment.Keys.GAMEDIR.get())
                        .orElseGet(() -> Paths.get("."));
            }
        } catch (Throwable ignored) {
        }
        return Paths.get(".");
    }
}
