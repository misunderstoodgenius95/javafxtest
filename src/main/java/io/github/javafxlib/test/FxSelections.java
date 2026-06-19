package io.github.javafxlib.test;

import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Helpers for simulating user selections in {@link ChoiceBox}, {@link ComboBox},
 * {@link CheckBox}, and {@link RadioButton} controls.
 */
public final class FxSelections {

    private static final Logger log = LoggerFactory.getLogger(FxSelections.class);

    private FxSelections() {}

    // -------------------------------------------------------------------------
    // ChoiceBox
    // -------------------------------------------------------------------------

    /** Selects {@code value} in a {@link ChoiceBox}. */
    public static <T> void select(ChoiceBox<T> choiceBox, T value) {
        if (choiceBox == null || value == null) throw new IllegalArgumentException("Arguments cannot be null");
        FxRobot.runAndWait(() -> choiceBox.getSelectionModel().select(value));
    }

    /** Selects the item at index {@code n} in a {@link ChoiceBox}. */
    public static <T> void selectAt(ChoiceBox<T> choiceBox, int n) {
        if (choiceBox == null) throw new IllegalArgumentException("ChoiceBox is null");
        if (choiceBox.getItems().isEmpty()) throw new IllegalArgumentException("ChoiceBox is empty");
        if (n < 0 || n >= choiceBox.getItems().size()) {
            throw new IndexOutOfBoundsException("Index " + n + " out of bounds for size " + choiceBox.getItems().size());
        }
        FxRobot.runAndWait(() -> choiceBox.setValue(choiceBox.getItems().get(n)));
    }

    /** Selects the first item in a {@link ChoiceBox}. */
    public static <T> void selectFirst(ChoiceBox<T> choiceBox) {
        selectAt(choiceBox, 0);
    }

    // -------------------------------------------------------------------------
    // ComboBox / ComboBoxBase
    // -------------------------------------------------------------------------

    /** Shows (opens) a {@link ComboBoxBase} (ComboBox, DatePicker, ColorPicker, …). */
    public static <T> void show(ComboBoxBase<T> comboBoxBase) {
        FxRobot.runAndWait(comboBoxBase::show);
    }

    /** Selects {@code value} in a {@link ComboBox}. */
    public static <T> void select(ComboBox<T> comboBox, T value) {
        if (comboBox == null || value == null) throw new IllegalArgumentException("Arguments cannot be null");
        FxRobot.runAndWait(() -> comboBox.getSelectionModel().select(value));
    }

    /** Selects the item at index {@code n} in a {@link ComboBox}. */
    public static <T> void selectAt(ComboBox<T> comboBox, int n) {
        if (comboBox == null) throw new IllegalArgumentException("ComboBox is null");
        if (comboBox.getItems().isEmpty()) throw new IllegalArgumentException("ComboBox is empty");
        if (n < 0 || n >= comboBox.getItems().size()) {
            throw new IndexOutOfBoundsException("Index " + n + " out of bounds for size " + comboBox.getItems().size());
        }
        FxRobot.runAndWait(() -> comboBox.getSelectionModel().select(n));
    }

    /** Selects the first item in a {@link ComboBox}. */
    public static <T> void selectFirst(ComboBox<T> comboBox) {
        selectAt(comboBox, 0);
    }

    // -------------------------------------------------------------------------
    // CheckBox via ObservableMap
    // -------------------------------------------------------------------------

    /**
     * Checks the {@link CheckBox} mapped to {@code key}.
     * If the entry is not yet in the map, a one-shot listener waits for it.
     */
    public static <K> void check(ObservableMap<K, CheckBox> map, K key) {
        if (map == null || key == null) throw new IllegalArgumentException("Arguments cannot be null");

        FxRobot.runAndWait(() -> {
            if (map.containsKey(key)) {
                activateCheckBox(map.get(key));
            } else {
                map.addListener(new MapChangeListener<>() {
                    @Override
                    public void onChanged(Change<? extends K, ? extends CheckBox> change) {
                        if (change.wasAdded() && change.getKey().equals(key)) {
                            activateCheckBox(change.getValueAdded());
                            map.removeListener(this);
                        }
                    }
                });
            }
        });
    }

    private static void activateCheckBox(CheckBox cb) {
        cb.setSelected(true);
        cb.fireEvent(new ActionEvent());
    }

    // -------------------------------------------------------------------------
    // RadioButton via ObservableMap
    // -------------------------------------------------------------------------

    /**
     * Fires the {@link RadioButton} mapped to {@code key}.
     * If the entry is not yet in the map, a one-shot listener waits for it.
     */
    public static <K> void selectRadio(ObservableMap<K, RadioButton> map, K key) {
        if (map == null || key == null) throw new IllegalArgumentException("Arguments cannot be null");

        FxRobot.runAndWait(() -> {
            if (map.containsKey(key)) {
                activateRadio(map.get(key));
            } else {
                map.addListener(new MapChangeListener<>() {
                    @Override
                    public void onChanged(Change<? extends K, ? extends RadioButton> change) {
                        if (change.wasAdded() && change.getKey().equals(key)) {
                            activateRadio(change.getValueAdded());
                            map.removeListener(this);
                        }
                    }
                });
            }
        });
    }

    /**
     * Fires the last {@link RadioButton} that is added to the map.
     * Useful for "select whatever arrives last" test scenarios.
     */
    public static <K> void selectLastRadio(ObservableMap<K, RadioButton> map) {
        if (map == null) throw new IllegalArgumentException("Map is null");
        FxRobot.runAndWait(() -> map.addListener((MapChangeListener<K, RadioButton>) change -> {
            if (change.wasAdded()) {
                activateRadio(change.getValueAdded());
            }
        }));
    }

    private static void activateRadio(RadioButton rb) {
        rb.setSelected(true);
        rb.fireEvent(new ActionEvent());
    }
}
