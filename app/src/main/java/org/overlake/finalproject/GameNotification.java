package org.overlake.finalproject;

public interface GameNotification {
    void onSelectedChange(int selections);
    void onAnimation(boolean inProgress);
    void onSolved(int solved);
}