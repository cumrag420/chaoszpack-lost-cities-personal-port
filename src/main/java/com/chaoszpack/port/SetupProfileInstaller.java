package com.chaoszpack.port;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Installs bundled Lost Cities profile and tuned gameplay configs on first launch.
 */
public final class SetupProfileInstaller {
    private static final Logger LOGGER = LogManager.getLogger(SetupProfileInstaller.class);
    private static final String SETUP_ROOT = "/setup/chaoszpack_setup/";
    private static final String MARKER_FILE = ".chaoszpack_setup_installed_v2";
    private static final String BUNDLED_TACZ_JAR = "/META-INF/jarjar/tacz-neoforge-1.21.1-1.2.0-hotfix.jar";
    private static final String TACZ_PACK_PREFIX = "assets/tacz/custom/tacz_default_gun/";
    private static final String TACZ_SOURCE_PATH = "/assets/tacz/custom/tacz_default_gun";
    private static final String TACZ_FOLDER_NAME = "tacz_default_gun";
    private static final Pattern MAX_THREADS_PATTERN = Pattern.compile("(?m)^(\\s*maxThreads\\s*=\\s*)(.+)$");
    private static final List<String> COMMON_CONFIGS = List.of(
            "lostcities-autogen-common.toml",
            "tacz-common.toml",
            "chaoscrafts_security_essentials-common.toml"
    );
    private static final List<String> SERVER_CONFIGS = List.of(
            "lostcities-server.toml",
            "tacz-server.toml",
            "minetraps-server.toml"
    );

    private SetupProfileInstaller() {
    }

    public static void install() {
        installIfNeeded(FMLPaths.GAMEDIR.get());
    }

    /**
     * Ensures {@code config/fml.toml} enforces {@code maxThreads = 1}, {@code tacz_default_gun}
     * is extracted, and the Lost Cities profile + tuned configs are installed under {@code gameDir}.
     */
    public static synchronized void installIfNeeded(Path gameDir) {
        if (gameDir == null) {
            return;
        }
        Path normalizedGameDir = gameDir.toAbsolutePath().normalize();
        Path configDir = normalizedGameDir.resolve("config");

        ensureSingleThreadedFmlConfig(configDir);
        ensureQuantifiedCpuMode(configDir);
        ensureModernFixDynamicResources(configDir);
        ensureTaczDefaultGunExtracted(normalizedGameDir);

        Path lostCitiesDir = configDir.resolve("lostcities");
        Path profilesDir = lostCitiesDir.resolve("profiles");
        Path markerPath = lostCitiesDir.resolve(MARKER_FILE);

        if (Files.exists(markerPath)) {
            return;
        }

        try {
            Files.createDirectories(profilesDir);
            copyResource(SETUP_ROOT + "profiles/aaaaaaaaz15Flat.json", profilesDir.resolve("aaaaaaaaz15Flat.json"));

            for (String cfg : COMMON_CONFIGS) {
                copyResource(SETUP_ROOT + cfg, configDir.resolve(cfg));
            }

            Path defaultConfigsDir = normalizedGameDir.resolve("defaultconfigs");
            Files.createDirectories(defaultConfigsDir);
            for (String cfg : SERVER_CONFIGS) {
                copyResource(SETUP_ROOT + cfg, configDir.resolve(cfg));
                copyResource(SETUP_ROOT + cfg, defaultConfigsDir.resolve(cfg));
            }

            Files.writeString(markerPath, "installed\n");
            LOGGER.info("[ChaosZPack] Installed Lost Cities profile and tuned gameplay configs into {}", configDir);
        } catch (IOException e) {
            LOGGER.error("[ChaosZPack] Failed to install ChaosZPack setup files", e);
        }
    }

    /**
     * Ensures {@code config/fml.toml} has {@code maxThreads = 1} to avoid parallel RegisterEvent races in Create.
     */
    public static void ensureSingleThreadedFmlConfig(Path configDir) {
        Path fmlConfig = configDir.resolve("fml.toml");
        try {
            if (!Files.exists(fmlConfig)) {
                Files.createDirectories(fmlConfig.getParent());
                Files.writeString(fmlConfig, "maxThreads = 1\n");
                LOGGER.info("[ChaosZPack] Created {} with maxThreads = 1", fmlConfig);
                return;
            }

            String content = Files.readString(fmlConfig);
            Matcher matcher = MAX_THREADS_PATTERN.matcher(content);
            if (matcher.find()) {
                if (!"1".equals(matcher.group(2).trim())) {
                    String updated = matcher.replaceFirst("$11");
                    Files.writeString(fmlConfig, updated);
                    LOGGER.info("[ChaosZPack] Updated maxThreads = 1 in {}", fmlConfig);
                }
            } else {
                String separator = content.endsWith("\n") || content.isEmpty() ? "" : "\n";
                Files.writeString(fmlConfig, content + separator + "maxThreads = 1\n");
                LOGGER.info("[ChaosZPack] Added maxThreads = 1 to {}", fmlConfig);
            }
        } catch (IOException e) {
            LOGGER.warn("[ChaosZPack] Failed to update {}", fmlConfig, e);
        }
    }

    /**
     * Generates {@code config/QuantifiedAPI/quantified_config.json} with GPU probing disabled
     * if it does not already exist, avoiding Vulkan/OpenCL probe JVMs and off-heap buffers at startup.
     */
    public static void ensureQuantifiedCpuMode(Path configDir) {
        Path quantifiedConfig = configDir.resolve("QuantifiedAPI").resolve("quantified_config.json");
        if (Files.exists(quantifiedConfig)) {
            return;
        }
        try {
            Files.createDirectories(quantifiedConfig.getParent());
            Files.writeString(quantifiedConfig, "{\"gpu\":{\"enabled\":false}}\n");
            LOGGER.info("[ChaosZPack] Created {} with CPU-only mode", quantifiedConfig);
        } catch (IOException e) {
            LOGGER.warn("[ChaosZPack] Failed to create {}", quantifiedConfig, e);
        }
    }

    /**
     * Generates {@code config/modernfix-mixins.properties} enabling dynamic resources
     * if it does not already exist, reducing peak startup RAM when ModernFix is installed.
     */
    public static void ensureModernFixDynamicResources(Path configDir) {
        Path modernFixConfig = configDir.resolve("modernfix-mixins.properties");
        if (Files.exists(modernFixConfig)) {
            return;
        }
        try {
            Files.createDirectories(modernFixConfig.getParent());
            Files.writeString(modernFixConfig, "mixin.perf.dynamic_resources=true\n");
            LOGGER.info("[ChaosZPack] Created {} with dynamic_resources=true", modernFixConfig);
        } catch (IOException e) {
            LOGGER.warn("[ChaosZPack] Failed to create {}", modernFixConfig, e);
        }
    }

    /**
     * Pre-extracts TaCZ's built-in {@code tacz_default_gun} pack using standard {@link ZipInputStream} I/O
     * to avoid Java NIO JarFileSystem {@code Bad file descriptor} failures on Jar-in-Jar archives on Linux/Java 21.
     */
    public static void ensureTaczDefaultGunExtracted(Path gameDir) {
        Path taczDir = gameDir.resolve("tacz");
        Path gunPackDir = taczDir.resolve(TACZ_FOLDER_NAME);
        Path displayDir = gunPackDir.resolve("display");
        Path metaFile = gunPackDir.resolve("gunpack.meta.json");

        try {
            if (Files.isDirectory(displayDir) && hasAnyEntry(displayDir) && Files.isRegularFile(metaFile)) {
                writeTaczExportState(taczDir);
                return;
            }

            try (InputStream rawJarStream = SetupProfileInstaller.class.getResourceAsStream(BUNDLED_TACZ_JAR)) {
                if (rawJarStream == null) {
                    LOGGER.warn("[ChaosZPack] Bundled TaCZ JAR not found at {}; skipping pre-extraction", BUNDLED_TACZ_JAR);
                    return;
                }

                Files.createDirectories(gunPackDir);
                int extractedCount = 0;
                try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(rawJarStream))) {
                    ZipEntry entry;
                    while ((entry = zis.getNextEntry()) != null) {
                        String name = entry.getName();
                        if (!entry.isDirectory() && name.startsWith(TACZ_PACK_PREFIX)) {
                            String rel = name.substring(TACZ_PACK_PREFIX.length());
                            if (!rel.isEmpty() && !rel.contains("..")) {
                                Path outFile = gunPackDir.resolve(rel).normalize();
                                if (outFile.startsWith(gunPackDir)) {
                                    Files.createDirectories(outFile.getParent());
                                    Files.copy(zis, outFile, StandardCopyOption.REPLACE_EXISTING);
                                    extractedCount++;
                                }
                            }
                        }
                        zis.closeEntry();
                    }
                }

                if (extractedCount > 0) {
                    writeTaczExportState(taczDir);
                    LOGGER.info("[ChaosZPack] Pre-extracted {} tacz_default_gun files into {}", extractedCount, gunPackDir);
                } else {
                    LOGGER.warn("[ChaosZPack] No entries found under {} inside {}", TACZ_PACK_PREFIX, BUNDLED_TACZ_JAR);
                }
            }
        } catch (IOException e) {
            LOGGER.error("[ChaosZPack] Failed to pre-extract tacz_default_gun", e);
        }
    }

    private static boolean hasAnyEntry(Path dir) throws IOException {
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.findFirst().isPresent();
        }
    }

    /**
     * Populates {@code tacz/.export-state.json} with TaCZ's exact source fingerprint so
     * {@code GetJarResources.exportFolderIfChanged} skips its Jar-in-Jar {@code copyPathBackedFolder} call.
     */
    private static void writeTaczExportState(Path taczDir) {
        try {
            Class<?> gunModClass = Class.forName("com.tacz.guns.GunMod");
            Class<?> getJarResourcesClass = Class.forName("com.tacz.guns.util.GetJarResources");
            URL sourceUrl = gunModClass.getResource(TACZ_SOURCE_PATH);
            if (sourceUrl == null) {
                return;
            }

            Method keyMethod = getJarResourcesClass.getDeclaredMethod(
                    "getExportStateKey", Class.class, String.class, String.class);
            keyMethod.setAccessible(true);
            String stateKey = (String) keyMethod.invoke(null, gunModClass, TACZ_SOURCE_PATH, TACZ_FOLDER_NAME);

            Method fpMethod = getJarResourcesClass.getDeclaredMethod("calculateSourceFingerprint", URL.class);
            fpMethod.setAccessible(true);
            String fingerprint = (String) fpMethod.invoke(null, sourceUrl);

            Method readMethod = getJarResourcesClass.getDeclaredMethod("readExportState", Path.class);
            readMethod.setAccessible(true);
            Object stateObj = readMethod.invoke(null, taczDir);

            var versionField = stateObj.getClass().getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.setInt(stateObj, 1);

            var entriesField = stateObj.getClass().getDeclaredField("entries");
            entriesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> entries = (Map<String, String>) entriesField.get(stateObj);
            entries.put(stateKey, fingerprint);

            Method writeMethod = getJarResourcesClass.getDeclaredMethod(
                    "writeExportState", Path.class, stateObj.getClass());
            writeMethod.setAccessible(true);
            writeMethod.invoke(null, taczDir, stateObj);
        } catch (Throwable t) {
            LOGGER.debug("[ChaosZPack] Could not pre-write TaCZ .export-state.json (non-fatal): {}", t.toString());
        }
    }

    private static void copyResource(String resourcePath, Path target) throws IOException {
        try (InputStream in = SetupProfileInstaller.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Missing bundled resource: " + resourcePath);
            }
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
