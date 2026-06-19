package io.github.javafxlib.test;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Window;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Low-level event simulation — fires JavaFX events directly without any GUI robot.
 *
 * All methods that touch scene-graph nodes are safe to call from any thread;
 * they dispatch onto the FX thread internally when required.
 */
public final class FxRobot {

    private static final Logger log = LoggerFactory.getLogger(FxRobot.class);

    private FxRobot() {}

    // -------------------------------------------------------------------------
    // Thread helpers
    // -------------------------------------------------------------------------

    /**
     * Runs {@code r} on the FX thread and waits for it to finish.
     *
     * @throws RuntimeException wrapping {@link InterruptedException} or
     *                          {@link TimeoutException} after 5 s
     */
    public static void runAndWait(Runnable r) {
        if (Platform.isFxApplicationThread()) {
            r.run();
            return;
        }
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                r.run();
            } finally {
                latch.countDown();
            }
        });
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new RuntimeException(new TimeoutException("FX runAndWait timed out after 5 s"));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    /**
     * Pumps all pending FX events without blocking the calling thread longer
     * than {@code timeoutMs} milliseconds.
     */
    public static void waitForFxEvents(long timeoutMs) {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(latch::countDown);
        try {
            latch.await(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Pumps pending FX events with a 500 ms default timeout. */
    public static void waitForFxEvents() {
        waitForFxEvents(500);
    }

    // -------------------------------------------------------------------------
    // Click / action
    // -------------------------------------------------------------------------

    /** Fires an {@link ActionEvent} on {@code control} (e.g. Button.fire()). */
    public static void clickOn(ButtonBase control) {
        runAndWait(control::fire);
    }

    /** Fires an {@link ActionEvent} on any control. */
    public static void fireAction(Control control) {
        runAndWait(() -> control.fireEvent(new ActionEvent()));
    }

    /** Looks up {@code cssQuery} in {@code scene} and fires the button. */
    public static void clickOn(String cssQuery, Scene scene) {
        runAndWait(() -> {
            Button button = (Button) scene.lookup(cssQuery);
            if (button == null) throw new IllegalArgumentException("No button found for: " + cssQuery);
            button.fire();
        });
    }

    // -------------------------------------------------------------------------
    // Mouse events
    // -------------------------------------------------------------------------

    /** Synthesises a primary-button click on {@code target}. */
    public static void primaryClick(Control target) {
        runAndWait(() -> target.fireEvent(buildMouseClick(MouseButton.PRIMARY, false, false)));
    }

    /** Synthesises a right-button click (popup trigger) on {@code target}. */
    public static void secondaryClick(Control target) {
        runAndWait(() -> target.fireEvent(buildMouseClick(MouseButton.SECONDARY, false, true)));
    }

    private static MouseEvent buildMouseClick(MouseButton button,
                                              boolean primaryDown,
                                              boolean secondaryDown) {
        return new MouseEvent(
                MouseEvent.MOUSE_CLICKED,
                0, 0, 0, 0,
                button, 1,
                false, false, false, false,   // shift ctrl alt meta
                primaryDown,
                false,                         // middle
                secondaryDown,
                false,                         // synthesized
                secondaryDown,                 // popup trigger
                false,                         // still since press
                null
        );
    }

    // -------------------------------------------------------------------------
    // Keyboard events
    // -------------------------------------------------------------------------

    /** Fires a KEY_PRESSED event for {@code keyCode} on {@code control}. */
    public static void keyPress(Control control, KeyCode keyCode) {
        runAndWait(() -> control.fireEvent(buildKeyPress(keyCode)));
    }

    /** Fires a KEY_PRESSED event for {@code keyCode} on {@code window}. */
    public static void keyPress(Window window, KeyCode keyCode) {
        runAndWait(() -> window.fireEvent(buildKeyPress(keyCode)));
    }

    private static KeyEvent buildKeyPress(KeyCode keyCode) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode,
                false, false, false, false);
    }

    // -------------------------------------------------------------------------
    // Text input
    // -------------------------------------------------------------------------

    /** Sets the text of a {@link TextField}. */
    public static void writeOn(TextField field, String text) {
        if (field == null) throw new IllegalArgumentException("TextField is null");
        if (text == null) throw new IllegalArgumentException("text is null");
        runAndWait(() -> field.setText(text));
    }

    /** Looks up {@code cssQuery} in {@code scene} and sets the text. */
    public static void writeOn(String cssQuery, String text, Scene scene) {
        runAndWait(() -> {
            TextField field = (TextField) scene.lookup(cssQuery);
            if (field == null) throw new IllegalArgumentException("No TextField found for: " + cssQuery);
            field.setText(text);
        });
    }

    // -------------------------------------------------------------------------
    // Spinners
    // -------------------------------------------------------------------------

    public static void setValue(Spinner<Integer> spinner, int value) {
        runAndWait(() -> spinner.getValueFactory().setValue(value));
    }

    public static void setValue(Spinner<Double> spinner, double value) {
        runAndWait(() -> spinner.getValueFactory().setValue(value));
    }

    // -------------------------------------------------------------------------
    // Date picker
    // -------------------------------------------------------------------------

    public static void openDatePicker(DatePicker datePicker) {
        runAndWait(datePicker::show);
    }
}
