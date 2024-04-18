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

        initialize(new String[]{
                "ORDERLY\nCLEAN, NEAT, TIDY, TRIM",
                "AUGMENTATIVE PREFIXES\nHYPER, SUPER, UBER, ULTRA",
                "BECOME LARGER\nBALLOON, MUSHROOM, SNOWBALL, SWELL",
                "ITEMS IN CLASSIC KIDS' GAMES\nDOMINO, JACK, MARBLE, STICK"
        });

        binding.deselect.setOnClickListener(v -> buttons.deselectAll());
        binding.shuffle.setOnClickListener(v -> buttons.shuffle());
        binding.submit.setOnClickListener(v -> submit());
        binding.start.setOnClickListener(v -> restart());
        onSelectedChange(0);

        countdownButtons = new Button[]
                {
                        binding.button0,
                        binding.button1,
                        binding.button2,
                        binding.button3
                };

        return binding.getRoot();
    }

    public void initialize(String[] strings) {
        if (strings.length != 4) {
            throw new IllegalArgumentException("Need 4 sets of options.");
        }

        this.wordGroups = new WordGroup[4];
        this.buttons = new MyButtonsHash(binding.wordGrid, this);
        String[] allWords = new String[16];
        for (int i = 0 ; i < strings.length; i++) {
            wordGroups[i] = new WordGroup(i, strings[i]);
            System.arraycopy(wordGroups[i].words, 0, allWords, i * 4, 4);
        }

        buttons.addWords(allWords);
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
