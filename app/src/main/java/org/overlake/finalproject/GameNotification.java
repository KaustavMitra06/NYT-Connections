package org.overlake.finalproject;

/**
 * Notifications generated from the Buttons cache that the main game can monitor.
 */
public interface GameNotification {
    /**
     * When the number of buttons selected changes.
     *
     * @param selections provides the number of buttons selected.
     */
    void onSelectedChange(int selections);

    /**
     * When animation starts or stops, to allow the activity to enable/disable buttons.
     *
     * @param inProgress true when animation is starting, false when it is stopping.
     */
    void onAnimation(boolean inProgress);

    /**
     * Provides the count of solved themes.
     *
     * @param solved provides the count of themes solved so that game can decide when to end.
     */
    void onSolved(int solved);
}