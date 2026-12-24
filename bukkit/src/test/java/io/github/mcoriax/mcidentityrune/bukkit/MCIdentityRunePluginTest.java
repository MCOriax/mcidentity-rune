package io.github.mcoriax.mcidentityrune.bukkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the plugin class loads beside an MCIdentity that is too old.
 *
 * <p>The check in {@code onEnable} can only refuse an old core with a clear
 * message when the plugin class links. A class that names a core type in a way
 * the JVM has to resolve while verifying it fails earlier, with a bare
 * class-loading error.</p>
 */
class MCIdentityRunePluginTest {

    private static final String CORE_PREFIX = "io.github.mcoriax.mcidentity.";
    private static final String ADDON_PREFIX = "io.github.mcoriax.mcidentityrune.";

    @Test
    @DisplayName("The plugin class links without a new enough core and reports it")
    void testLinksWithoutTheCore() {
        ClassLoader loader = new CoreHidingLoader(getClass().getClassLoader());

        Class<?> plugin = assertDoesNotThrow(() -> Class.forName(
                ADDON_PREFIX + "bukkit.MCIdentityRunePlugin", true, loader));
        assertDoesNotThrow(() -> Class.forName(ADDON_PREFIX + "bukkit.MCIdentityRuneLifecycle", true, loader));

        assertSame(loader, plugin.getClassLoader());
        // The server reads the constructor and the methods when it starts the plugin.
        assertDoesNotThrow(() -> plugin.getDeclaredConstructor());
        assertDoesNotThrow(plugin::getDeclaredMethods);
        assertFalse(MCIdentityRuneLifecycle.isCoreSupported(loader));
    }

    @Test
    @DisplayName("The core this plugin is built against is supported")
    void testCurrentCoreIsSupported() {
        assertTrue(MCIdentityRuneLifecycle.isCoreSupported(getClass().getClassLoader()));
    }

    /**
     * Defines this add-on's classes itself, so their references resolve through
     * it, and refuses every core class.
     */
    private static final class CoreHidingLoader extends ClassLoader {

        CoreHidingLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.startsWith(CORE_PREFIX)) {
                throw new ClassNotFoundException(name);
            }
            if (!name.startsWith(ADDON_PREFIX)) {
                return super.loadClass(name, resolve);
            }
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                if (loaded == null) {
                    loaded = define(name);
                }
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }
        }

        private Class<?> define(String name) throws ClassNotFoundException {
            try (InputStream in = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                if (in == null) {
                    throw new ClassNotFoundException(name);
                }
                byte[] bytes = in.readAllBytes();
                return defineClass(name, bytes, 0, bytes.length);
            } catch (IOException e) {
                throw new ClassNotFoundException(name, e);
            }
        }
    }
}
