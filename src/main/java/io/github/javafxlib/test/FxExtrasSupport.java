package io.github.javafxlib.test;

/**
 * Optional wrappers for third-party controls (ControlsFX, GemsFX).
 *
 * <p>Compile-time availability:
 * <ul>
 *   <li>{@link #selectFirstSearchable} requires {@code org.controlsfx:controlsfx} on the classpath.</li>
 *   <li>{@link #openYearMonthPicker} requires {@code com.dlsc.gemsfx:gemsfx} on the classpath.</li>
 * </ul>
 *
 * If those libraries are not present, simply don't call these methods.
 */
public final class FxExtrasSupport {

    private FxExtrasSupport() {}

    /**
     * Selects the first item in a ControlsFX {@code SearchableComboBox}.
     *
     * @param searchableBox must not be null or empty
     */
    public static <T> void selectFirstSearchable(
            org.controlsfx.control.SearchableComboBox<T> searchableBox) {
        if (searchableBox == null) throw new IllegalArgumentException("SearchableComboBox is null");
        if (searchableBox.getItems().isEmpty()) throw new IllegalArgumentException("SearchableComboBox is empty");
        FxRobot.runAndWait(() -> searchableBox.setValue(searchableBox.getItems().get(0)));
    }

    /**
     * Opens a GemsFX {@code YearMonthPicker} popup.
     */
    public static void openYearMonthPicker(com.dlsc.gemsfx.YearMonthPicker picker) {
        if (picker == null) throw new IllegalArgumentException("YearMonthPicker is null");
        FxRobot.runAndWait(picker::show);
    }
}
