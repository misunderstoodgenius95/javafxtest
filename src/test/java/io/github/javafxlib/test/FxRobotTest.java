package io.github.javafxlib.test;

import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Example unit tests demonstrating the library without TestFX.
 */
@ExtendWith(JavaFxExtension.class)
class FxRobotTest {

    @BeforeAll
    static void start() {
        JavaFxExtension.ensureStarted();
    }

    // -------------------------------------------------------------------------
    // FxRobot
    // -------------------------------------------------------------------------

    @Test
    void buttonFiresActionEvent() {
        AtomicBoolean fired = new AtomicBoolean(false);
        Button[] holder = new Button[1];

        FxRobot.runAndWait(() -> {
            Button btn = new Button("Click me");
            btn.setOnAction(e -> fired.set(true));
            holder[0] = btn;
        });

        FxRobot.clickOn(holder[0]);
        FxRobot.waitForFxEvents();

        assertTrue(fired.get(), "Button action should have fired");
    }

    @Test
    void writeOnSetsTextFieldContent() {
        TextField[] holder = new TextField[1];
        FxRobot.runAndWait(() -> holder[0] = new TextField());

        FxRobot.writeOn(holder[0], "hello world");
        FxRobot.waitForFxEvents();

        assertEquals("hello world", holder[0].getText());
    }

    @Test
    void spinnerIntegerValue() {
        @SuppressWarnings("unchecked")
        Spinner<Integer>[] holder = new Spinner[1];
        FxRobot.runAndWait(() -> holder[0] = new Spinner<>(0, 100, 0));

        FxRobot.setValue(holder[0], 42);
        FxRobot.waitForFxEvents();

        assertEquals(42, holder[0].getValue());
    }

    // -------------------------------------------------------------------------
    // FxSelections
    // -------------------------------------------------------------------------

    @Test
    void choiceBoxSelectsValue() {
        @SuppressWarnings("unchecked")
        ChoiceBox<String>[] holder = new ChoiceBox[1];
        FxRobot.runAndWait(() -> {
            holder[0] = new ChoiceBox<>();
            holder[0].getItems().addAll("Alpha", "Beta", "Gamma");
        });

        FxSelections.select(holder[0], "Beta");
        FxRobot.waitForFxEvents();

        assertEquals("Beta", holder[0].getValue());
    }

    @Test
    void choiceBoxSelectAtIndex() {
        @SuppressWarnings("unchecked")
        ChoiceBox<String>[] holder = new ChoiceBox[1];
        FxRobot.runAndWait(() -> {
            holder[0] = new ChoiceBox<>();
            holder[0].getItems().addAll("One", "Two", "Three");
        });

        FxSelections.selectAt(holder[0], 2);
        FxRobot.waitForFxEvents();

        assertEquals("Three", holder[0].getValue());
    }

    @Test
    void choiceBoxSelectAtIndexOutOfBoundsThrows() {
        @SuppressWarnings("unchecked")
        ChoiceBox<String>[] holder = new ChoiceBox[1];
        FxRobot.runAndWait(() -> {
            holder[0] = new ChoiceBox<>();
            holder[0].getItems().addAll("A", "B");
        });

        assertThrows(IndexOutOfBoundsException.class,
                () -> FxSelections.selectAt(holder[0], 5));
    }

    @Test
    void comboBoxSelectFirst() {
        @SuppressWarnings("unchecked")
        ComboBox<String>[] holder = new ComboBox[1];
        FxRobot.runAndWait(() -> {
            holder[0] = new ComboBox<>();
            holder[0].getItems().addAll("X", "Y", "Z");
        });

        FxSelections.selectFirst(holder[0]);
        FxRobot.waitForFxEvents();

        assertEquals("X", holder[0].getValue());
    }
}
