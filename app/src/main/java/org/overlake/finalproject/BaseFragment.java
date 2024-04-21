package org.overlake.finalproject;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentResultListener;
import androidx.navigation.fragment.NavHostFragment;

/**
 * Base Fragment contains the common functions across all fragments in the game.
 * There are two types of fragments:
 *  - Multi - A fragment that contains a fragment for each player.
 *  - Player - A single fragment that is a child of the Multi fragment.
 */
public class BaseFragment extends Fragment {
    /**
     * The following strings are keys used in the Bundle to pass data across fragments.
     */
    public static final String GAME_OVER = "gameOver";
    public static final String STATUS = "status";
    protected CountDownTimer timer;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    /**
     * Get player id for the fragment (top or bottom) by looking at the tag associated.
     * Each of the "fragment_multi_*" is expected to have tags "player0" and "player1".
     *
     * @param container Available during onCreateView.
     * @return either 0, 1 or -1 (single player).
     */
    protected static int getPlayerId(ViewGroup container) {
        return Integer.parseInt(container.getTag().toString());
    }

    /**
     * Get the parent fragment manager from the "Multi" fragment so that all fragments can
     * communicate with each other. This is decided by checking if the parent of the current
     * fragment is the NavHostFragment (i.e. Multi), then use the current fragment. If it is not,
     * that means it is a child fragment and must use the parent fragment's context.
     *
     * @return Fragment manager common to all the fragments.
     */
    protected FragmentManager getManager() {
        Fragment fragment = getParentFragment();
        return fragment instanceof NavHostFragment ?
                getParentFragmentManager() :
                fragment.getParentFragmentManager();
    }

    /**
     * Subscribe to changes from the fragment. Note that there can be only one subscriber for
     * each key and a new subscription request replaces the previously set subscription.
     * Thus, key is appended with "0" or "1" to indicate if both player fragments need the data.
     *
     * @param key      Class name (with an optional 0/1 player id).
     * @param listener Callback function that receives the bundle containing the update.
     */
    protected void setFragmentResultListener(String key, FragmentResultListener listener) {
        getManager().setFragmentResultListener(key, this, listener);
    }

    /**
     * Send changes out from the fragment to the listener.
     *
     * @param component name of the component.
     * @param key       key for the data.
     * @param data      value.
     */
    protected void setFragmentResult(String component, String key, int data) {
        Bundle result = new Bundle();
        result.putInt(key, data);
        getManager().setFragmentResult(component, result);
    }

    /**
     * Clear old fragment results from previous game instances.
     *
     * @param component name of the component.
     */
    protected void clearFragmentResult(String component) {
        getManager().clearFragmentResult(component);
    }
}
