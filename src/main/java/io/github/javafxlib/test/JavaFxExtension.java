package io.github.javafxlib.test;

import javafx.application.Platform;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * JUnit 5 extension that starts the JavaFX runtime once per test run.
 *
 * <p>Usage:
 * <pre>{@code
 * @ExtendWith(JavaFxExtension.class)
 * class MyUITest {
 *     // FX runtime is guaranteed to be running here
 * }
 * }</pre>
 *
 * <p>The extension is idempotent: subsequent calls from other test classes
 * are no-ops because {@link Platform#startup(Runnable)} throws
 * {@link IllegalStateException} when the toolkit is already running, which
 * the extension catches silently.
 */
public class JavaFxExtension
        implements BeforeAllCallback, ExtensionContext.Store.CloseableResource {

    private static final Logger log = LoggerFactory.getLogger(JavaFxExtension.class);

    /** Guards against starting the toolkit more than once across all test classes. */
    private static final AtomicBoolean started = new AtomicBoolean(false);

    /**
     * Ensures the JavaFX toolkit is running.
     * Safe to call multiple times from multiple test classes.
     */
    public static void ensureStarted() {
        if (!started.compareAndSet(false, true)) {
            return; // already started
        }
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
            Platform.setImplicitExit(false);
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new RuntimeException("JavaFX toolkit startup timed out after 10 s");
            }
            log.debug("JavaFX toolkit started via Platform.startup()");
        } catch (IllegalStateException e) {
            // Toolkit was already running (e.g. another extension or test started it)
            log.debug("JavaFX toolkit was already running — skipping startup");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for JavaFX startup", e);
        }
    }

    // -------------------------------------------------------------------------
    // BeforeAllCallback
    // -------------------------------------------------------------------------

    @Override
    public void beforeAll(ExtensionContext context) {
        ensureStarted();
        // Register this instance in the root store so close() is called once
        // at the end of the entire test run (JUnit 5 lifecycle).
        context.getRoot()
               .getStore(ExtensionContext.Namespace.GLOBAL)
               .getOrComputeIfAbsent(JavaFxExtension.class.getName(), k -> this);
    }

    // -------------------------------------------------------------------------
    // CloseableResource — called once after all tests finish
    // -------------------------------------------------------------------------

    @Override
    public void close() {
        // Intentionally NOT calling Platform.exit() — doing so would kill the
        // JVM's FX thread mid-run if other tests are still using it.
        // If you need a clean shutdown, call Platform.exit() manually in an
        // @AfterAll of your outermost test class.
        log.debug("JavaFxExtension.close() — FX platform left running");
    }
}
