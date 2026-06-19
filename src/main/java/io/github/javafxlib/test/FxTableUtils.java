package io.github.javafxlib.test;

import javafx.collections.ObservableList;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Helpers for interacting with {@link TableView} in tests.
 *
 * <p>All row lookups trigger a layout pass first so the scene graph is
 * populated before searching for {@code .table-row-cell} nodes.
 */
public final class FxTableUtils {

    private static final Logger log = LoggerFactory.getLogger(FxTableUtils.class);

    private FxTableUtils() {}

    // -------------------------------------------------------------------------
    // Row lookup
    // -------------------------------------------------------------------------

    /**
     * Returns the {@link TableRow} at zero-based {@code rowIndex}.
     * Must be called on the FX thread.
     */
    @SuppressWarnings("unchecked")
    public static <T> TableRow<T> getRow(TableView<T> tableView, int rowIndex) {
        tableView.layout();
        return (TableRow<T>) tableView.lookupAll(".table-row-cell")
                .stream()
                .filter(n -> n instanceof TableRow)
                .skip(rowIndex)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "TableRow not found at index " + rowIndex));
    }

    // -------------------------------------------------------------------------
    // Context menu
    // -------------------------------------------------------------------------

    /**
     * Right-clicks the row at {@code rowIndex} to trigger its context menu,
     * then shows the menu at the row's scene coordinates.
     */
    public static <T> void openContextMenu(TableView<T> tableView, int rowIndex) {
        FxRobot.runAndWait(() -> {
            TableRow<T> row = getRow(tableView, rowIndex);
            FxRobot.secondaryClick(row);
            double x = row.localToScene(0, 0).getX();
            double y = row.localToScene(0, 0).getY();
            if (row.getContextMenu() != null) {
                row.getContextMenu().show(row, x, y);
            }
        });
    }

    /**
     * Opens the context menu on {@code rowIndex} and fires the menu item at
     * {@code menuItemIndex}, then hides the menu.
     */
    public static <T> void fireContextMenuItem(TableView<T> tableView, int rowIndex, int menuItemIndex) {
        FxRobot.runAndWait(() -> {
            TableRow<T> row = getRow(tableView, rowIndex);
            ContextMenu menu = row.getContextMenu();
            if (menu == null) {
                throw new IllegalStateException("No ContextMenu on row " + rowIndex);
            }
            ObservableList<MenuItem> items = menu.getItems();
            if (items.isEmpty()) throw new IllegalStateException("ContextMenu has no items");
            if (menuItemIndex < 0 || menuItemIndex >= items.size()) {
                throw new IndexOutOfBoundsException(
                        "Menu item index " + menuItemIndex + " out of bounds for size " + items.size());
            }
            items.get(menuItemIndex).fire();
            menu.hide();
        });
    }

    // -------------------------------------------------------------------------
    // Waiting for table population
    // -------------------------------------------------------------------------

    /**
     * Blocks until {@code tableView} has at least one item, or {@code timeoutMs}
     * elapses, whichever comes first.
     *
     * @return true if items were present before the timeout
     */
    public static <T> boolean waitForItems(TableView<T> tableView, long timeoutMs) {
        if (!tableView.getItems().isEmpty()) return true;

        CountDownLatch latch = new CountDownLatch(1);
        tableView.getItems().addListener(
                (javafx.collections.ListChangeListener<T>) c -> {
                    if (!tableView.getItems().isEmpty()) latch.countDown();
                }
        );

        // also check immediately on FX thread in case items were added before listener was attached
        FxRobot.runAndWait(() -> {
            if (!tableView.getItems().isEmpty()) latch.countDown();
        });

        try {
            return latch.await(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Blocks until {@code tableView} has at least one item with a 2-second timeout.
     *
     * @throws RuntimeException if the timeout expires before items appear
     */
    public static <T> void waitForItems(TableView<T> tableView) {
        boolean populated = waitForItems(tableView, 2000);
        if (!populated) {
            throw new RuntimeException(new TimeoutException("TableView was still empty after 2 s"));
        }
    }

    /**
     * Blocks until the list size drops to {@code expectedSize} within {@code timeoutMs},
     * then returns the actual size at that moment.
     *
     * <p>Handy for asserting that a delete operation removed a row.
     */
    public static <T> int waitForSize(ObservableList<T> list, int expectedSize, long timeoutMs) {
        if (list.size() == expectedSize) return list.size();

        CountDownLatch latch = new CountDownLatch(1);
        list.addListener((javafx.collections.ListChangeListener<T>) c -> {
            if (list.size() == expectedSize) latch.countDown();
        });

        try {
            latch.await(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return list.size();
    }
}
