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

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentWordGridBinding.inflate(inflater);

        playerId = getPlayerId(container);
        wordGroups = WordGroup.loadFromDatabase(getContext());
        buttons = new MyButtonsHash(binding.wordGrid, this, this.wordGroups, playerId != -1);

        binding.deselect.setOnClickListener(v -> buttons.deselectAll());
        binding.shuffle.setOnClickListener(v -> buttons.shuffle());
        binding.submit.setOnClickListener(v -> submit());
        binding.play.setOnClickListener(v -> restart());
        onSelectedChange(0);

        countdownButtons = new Button[]
                {
                        binding.button0,
                        binding.button1,
                        binding.button2,
                        binding.button3
                };

        if (buttons.isMultiPlayer()) {
            clearFragmentResult(GAME_OVER + 0);
            clearFragmentResult(GAME_OVER + 1);
            setFragmentResultListener(GAME_OVER + playerId, (requestKey, result) -> {
                int player = result.getInt(STATUS);
                endGame(player == playerId, false);
            });
        }

        return binding.getRoot();
    }

    /**
     * Checks if selected words are in a word group.
     */
    public void submit() {
        if (!buttons.validSelection()) {
            Toast.makeText(getContext(), R.string.already_guessed, Toast.LENGTH_SHORT).show();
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
                Toast.makeText(getContext(), R.string.one_away, Toast.LENGTH_SHORT).show();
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

        if (buttons.isMultiPlayer() && notifyOther) {
            int otherPlayerId = playerId == 0 ? 1 : 0;
            int winner = won ? playerId : otherPlayerId;
            setFragmentResult(GAME_OVER + otherPlayerId, STATUS, winner);
        }
    }

    /**
     * Navigate to the current fragment to restart the game.
     */
    private void restart() {
        findNavController(binding.wordGrid)
                .navigate(buttons.isMultiPlayer() ?
                        R.id.action_multiUserFragment_self :
                        R.id.action_singleUserFragment_self);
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