package org.overlake.finalproject;

import static androidx.navigation.Navigation.findNavController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import org.overlake.finalproject.databinding.FragmentWordGridBinding;

/**
 * Main game fragment that controls the logic of the game.
 */
public class WordGridFragment extends BaseFragment implements GameNotification {
    private FragmentWordGridBinding binding;
    private WordGroup[] wordGroups;
    private MyButtonsHash buttons;
    private int chancesRemaining = 4;
    private Button[] countdownButtons;
    private int playerId;
    private boolean timerActive;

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
        binding = FragmentWordGridBinding.inflate(inflater);
        countdownButtons = new Button[]
                {
                        binding.button0,
                        binding.button1,
                        binding.button2,
                        binding.button3
                };

        playerId = getPlayerId(container);
        wordGroups = WordGroup.loadFromDatabase(getContext());
        buttons = new MyButtonsHash(binding.wordGrid, this, this.wordGroups, playerId != SINGLE_PLAYER_ID);

        binding.deselect.setOnClickListener(v -> buttons.deselectAll());
        binding.shuffle.setOnClickListener(v -> buttons.shuffle());
        binding.submit.setOnClickListener(v -> submit());
        binding.play.setOnClickListener(v -> restart());
        onSelectedChange(0);

        // Listen for other player notifying that they won.
        // Timer expiry fires this notification.
        setFragmentResultListener(GAME_OVER + playerId, (requestKey, result) -> {
            buttons.enqueueLost(() -> {
                endGame(result.getInt(WINNER) == playerId, false);
                return true;
            });
        });

        // Listen for timer ticks and update the progress bar.
        setFragmentResultListener(TIMER + playerId, (requestKey, result) -> {
            if (!timerActive) {
                timerActive = true;
                binding.progressBar.setVisibility(View.VISIBLE);
            }
            int step = result.getInt(TICK);
            binding.progressBar.setProgress(step, true);
        });

        return binding.getRoot();
    }

    /**
     * Checks if selected words are in a word group.
     */
    public void submit() {
        if (!buttons.validSelection()) {
            if (!showToast(R.string.already_guessed)) {
                buttons.jiggleIncorrectSelection();
            }
            return;
        }
        int maxSolved = 0;
        WordGroup bestWordGroup = null;
        for (WordGroup wordGroup : wordGroups) {
            int solvedCount = buttons.allWordsSelected(wordGroup);
            if (solvedCount > maxSolved) {
                bestWordGroup = wordGroup;
                maxSolved = solvedCount;
            }
        }

        switch (maxSolved) {
            case 4:
                buttons.setSolved(bestWordGroup);
                return;
            case 3:
                if (!showToast(R.string.one_away)) {
                    buttons.jiggleIncorrectSelection();
                }
                break;
            default:
                buttons.jiggleIncorrectSelection();
                break;
        }

        chancesRemaining--;
        countdownButtons[chancesRemaining].setVisibility(View.INVISIBLE);
        if (chancesRemaining == 0) {
            endGame(false, true);
        }
    }

    /**
     * Only in single player mode, show the toast.
     *
     * @param id Id in the string resource.
     * @return true if the toast was shown, false otherwise.
     */
    private boolean showToast(int id) {
        if (!buttons.isMultiPlayer()) {
            Toast.makeText(getContext(), id, Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    /**
     * End the current game by swapping out buttons the user can click.
     *
     * @param won         true if the player won the game.
     * @param notifyOther true if the other play needs to be notified.
     */
    private void endGame(boolean won, boolean notifyOther) {
        if (!won) buttons.setLostStatus();

        Utilities.updateVisibility(binding.submit, false);
        Utilities.updateVisibility(binding.shuffle, false);
        Utilities.updateVisibility(binding.deselect, false);
        Utilities.updateVisibility(binding.play, true);
        binding.progressBar.setVisibility(View.INVISIBLE);

        if (notifyOther) {
            if (buttons.isMultiPlayer()) {
                int otherPlayerId = playerId == 0 ? 1 : 0;
                int winner = won ? playerId : otherPlayerId;
                setFragmentResult(GAME_OVER + otherPlayerId, WINNER, winner);
            }

            // Let parent fragment know game is done so that the timer can be stopped.
            setFragmentResult(GAME_OVER, WINNER, 0);
        }
    }

    /**
     * Navigate to the current fragment to restart the game.
     */
    private void restart() {
        findNavController(binding.wordGrid)
                .navigate(buttons.isMultiPlayer() ?
                        MultiUserFragmentDirections.actionMultiUserFragmentSelf(timerActive) :
                        SingleUserFragmentDirections.actionSingleUserFragmentSelf(timerActive)
                );
    }

    /**
     * Update the buttons the user can click as selected buttons count is updated.
     * Submit is allowed when 4 buttons are selected.
     * Deselect is allowed when one or more buttons are selected.
     *
     * @param selections provides the number of buttons selected.
     */
    @Override
    public void onSelectedChange(int selections) {
        Utilities.updateEnabled(binding.submit, selections == 4);
        Utilities.updateEnabled(binding.deselect, selections > 0);
    }

    /**
     * When animation is in progress, disable the buttons. When it ends, restore the button states.
     *
     * @param inProgress true when animation is starting, false when it is stopping.
     */
    @Override
    public void onAnimation(boolean inProgress) {
        Utilities.updateEnabled(binding.shuffle, !inProgress);
        onSelectedChange(inProgress ? 0 : buttons.getSelectedCount());
    }

    /**
     * When all themes are solved, end the game.
     *
     * @param solved provides the count of themes solved so that game can decide when to end.
     */
    @Override
    public void onSolved(int solved) {
        if (solved == 4) {
            endGame(true, true);
        }
    }
}