package org.overlake.finalproject;

import static androidx.navigation.Navigation.findNavController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import org.overlake.finalproject.databinding.FragmentWordGridBinding;

/**
 * Main game fragment that controls the logic of the game.
 */
public class WordGridFragment extends Fragment implements GameNotification {
    private FragmentWordGridBinding binding;
    private WordGroup[] wordGroups;
    private MyButtonsHash buttons;
    private int chancesRemaining = 4;
    private Button[] countdownButtons;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentWordGridBinding.inflate(inflater);

        binding.deselect.setOnClickListener(v -> buttons.deselectAll());
        binding.shuffle.setOnClickListener(v -> buttons.shuffle());
        binding.submit.setOnClickListener(v -> submit());
        binding.start.setOnClickListener(v -> restart());
        onSelectedChange(0);

        this.wordGroups = WordGroup.loadFromDatabase(getContext());
        this.buttons = new MyButtonsHash(binding.wordGrid, this, this.wordGroups);

        countdownButtons = new Button[]
                {
                        binding.button0,
                        binding.button1,
                        binding.button2,
                        binding.button3
                };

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
            endGame();
        }
    }

    /**
     * End the current game by swapping out buttons the user can click.
     */
    private void endGame() {
        binding.submit.setVisibility(View.INVISIBLE);
        binding.shuffle.setVisibility(View.INVISIBLE);
        binding.deselect.setVisibility(View.INVISIBLE);
        binding.start.setVisibility(View.VISIBLE);
    }

    /**
     * Navigate to the current fragment to restart the game.
     */
    private void restart() {
        findNavController(binding.wordGrid)
                .navigate(R.id.action_wordGridFragment_to_wordGridFragment);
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
        updateEnabled(binding.submit, selections == 4);
        updateEnabled(binding.deselect, selections > 0);
    }

    /**
     * When animation is in progress, disable the buttons. When it ends, restore the button states.
     *
     * @param inProgress true when animation is starting, false when it is stopping.
     */
    @Override
    public void onAnimation(boolean inProgress) {
        updateEnabled(binding.shuffle, !inProgress);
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
            endGame();
        }
    }

    /**
     * With custom button resources, select the background depending on the state of the button.
     *
     * @param button  button to be enabled or disabled.
     * @param enabled the state of the button.
     */
    private void updateEnabled(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setBackgroundResource(enabled ?
                R.drawable.rectangle_button_default :
                R.drawable.rectangle_button_selected);
    }
}