package org.overlake.finalproject;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentResultListener;
import androidx.navigation.fragment.NavHostFragment;

/**
 * Base Fragment contains the common functions across all fragments in the game.
 * There are two types of fragments:
 *  - Single/Multi - A parent fragment that contains a fragment for one or two players.
 *  - Player - The word grid fragment.
 */
public class BaseFragment extends Fragment {
    /**
     * The following strings are keys used in the Bundle to pass data across fragments.
     */
    public static final String GAME_OVER = "gameOver";
    public static final String WINNER = "winner";
    public static final String TIMER = "timer";
    public static final String TICK = "tick";
    public static final int SINGLE_PLAYER_ID = -1;
    public static final int NO_PLAYER_ID = -2;
    private CountDownTimer timer;

    /**
     * Called to have the fragment instantiate its user interface view.
     *
     * @param inflater           The LayoutInflater object that can be used to inflate
     *                           any views in the fragment,
     * @param container          If non-null, this is the parent view that the fragment's
     *                           UI should be attached to.  The fragment should not add the view itself,
     *                           but this can be used to generate the LayoutParams of the view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     *                           from a previous saved state as given here.
     * @return Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Bundle bundle = getArguments();
        if (bundle != null && bundle.getBoolean(TIMER)) {
            Long duration = Long.parseLong(getString(R.string.duration));
            timer = new CountDownTimer(duration * 1000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    broadcastResult(TIMER, TICK, (int) (millisUntilFinished / 1000));
                }

                @Override
                public void onFinish() {
                    broadcastResult(GAME_OVER, WINNER, NO_PLAYER_ID);
                }
            };
            setFragmentResultListener(GAME_OVER, (requestKey, result) -> timer.cancel());
            timer.start();
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    /**
     * Called when the view previously created by onCreateView has been detached from the fragment.
     */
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
     * Subscribe to changes from the fragment. Note that there can be only one subscriber for
     * each key and a new subscription request replaces the previously set subscription.
     * Thus, key is appended with "0" or "1" to indicate if both player fragments need the data.
     *
     * @param key      Class name (with an optional 0/1 player id).
     * @param listener Callback function that receives the bundle containing the update.
     */
    protected void setFragmentResultListener(String key, FragmentResultListener listener) {
        // Clear old fragment results from previous game instances.
        getManager().clearFragmentResult(key);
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
     * Send result to all listeners using setFragmentResult helper.
     *
     * @param component Component raising the event.
     * @param key       key of the data.
     * @param data      integer value.
     */
    private void broadcastResult(String component, String key, int data) {
        for (int i = -1; i < 2; i++) {
            setFragmentResult(component + i, key, data);
        }
    }

    /**
     * Get the parent fragment manager from the "Multi" fragment so that all fragments can
     * communicate with each other. This is decided by checking if the parent of the current
     * fragment is the NavHostFragment (i.e. Multi), then use the current fragment. If it is not,
     * that means it is a child fragment and must use the parent fragment's context.
     *
     * @return Fragment manager common to all the fragments.
     */
    private FragmentManager getManager() {
        Fragment fragment = getParentFragment();
        return fragment instanceof NavHostFragment ?
                getParentFragmentManager() :
                fragment.getParentFragmentManager();
    }
}