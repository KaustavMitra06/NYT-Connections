package org.overlake.finalproject;

import static androidx.navigation.Navigation.findNavController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import org.overlake.finalproject.databinding.FragmentWordGridBinding;

public class WordGridFragment extends Fragment implements GameNotification {
    private FragmentWordGridBinding binding;
    private WordGroup[] wordGroups;
    private MyButtonsHash buttons;
    private int chancesRemaining = 4;

    private Button[] countdownButtons;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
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
        for (WordGroup wordGroup : wordGroups) {
            if (buttons.areAllWordsSelected(wordGroup)) {
                buttons.setSolved(wordGroup);
                return;
            }
        }
        chancesRemaining--;
        countdownButtons[chancesRemaining].setVisibility(View.INVISIBLE);
        if (chancesRemaining == 0) {
            endGame();
        }
    }

    private void endGame() {
        binding.submit.setVisibility(View.INVISIBLE);
        binding.shuffle.setVisibility(View.INVISIBLE);
        binding.deselect.setVisibility(View.INVISIBLE);
        binding.start.setVisibility(View.VISIBLE);
    }

    private void restart() {
        findNavController(binding.wordGrid)
                .navigate(R.id.action_wordGridFragment_to_wordGridFragment);
    }

    @Override
    public void onSelectedChange(int selections) {
        updateEnabled(binding.submit, selections == 4);
        updateEnabled(binding.deselect, selections > 0);
    }

    @Override
    public void onAnimation(boolean inProgress) {
        updateEnabled(binding.shuffle, !inProgress);
        onSelectedChange(inProgress ? 0 : buttons.getSelectedCount());
    }

    @Override
    public void onSolved(int solved) {
        if (solved == 4) {
            endGame();
        }
    }

    private void updateEnabled(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setBackgroundResource(enabled ? R.drawable.rectangle_button_default : R.drawable.rectangle_button_selected);
    }
}
