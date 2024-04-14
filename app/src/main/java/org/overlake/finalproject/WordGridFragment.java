package org.overlake.finalproject;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;

import androidx.fragment.app.Fragment;

import org.overlake.finalproject.databinding.FragmentWordGridBinding;

public class WordGridFragment extends Fragment {
    private Game game;
    private GridLayout wordGrid;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        FragmentWordGridBinding binding = FragmentWordGridBinding.inflate(inflater);

        wordGrid = binding.wordGrid;

        game = new Game();
        game.Initialize(wordGrid, new String[]{
                "ORDERLY\nCLEAN, NEAT, TIDY, TRIM",
                "AUGMENTATIVE PREFIXES\nHYPER, SUPER, UBER, ULTRA",
                "BECOME LARGER\nBALLOON, MUSHROOM, SNOWBALL, SWELL",
                "ITEMS IN CLASSIC KIDS' GAMES\nDOMINO, JACK, MARBLE, STICK"
        });

        populateWordGrid();

        return binding.getRoot();
    }

    private void populateWordGrid() {
        String[] sampleWords = {
                "Apple", "Orange", "Banana", "Strawberry",
                "Cat", "Dog", "Bird", "Elephant",
                "Blue", "Red", "Green", "Yellow",
                "Sun", "Moon", "Star", "Sky"
        };

        for (int i = 0; i < sampleWords.length; i++) {
            Button wordButton = new Button(requireContext());
            wordButton.setId(i);
            wordButton.setText(sampleWords[i]);
            wordButton.setTextSize(12f);
            wordButton.setTextColor(Color.BLACK);
            wordButton.setBackgroundResource(R.drawable.rectangle_button_unselected);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 220; //GridLayout.LayoutParams.WRAP_CONTENT;
            params.height = 220;// GridLayout.LayoutParams.WRAP_CONTENT;
            params.rowSpec = GridLayout.spec(i / 4, 1,1.f);
            params.columnSpec = GridLayout.spec(i % 4, 1,1.f);
            if (i < 1) {
                params.columnSpec = GridLayout.spec(i,4, 1.f);
            }
            if (i >=1 && i<4) {
                continue;
            }
            wordButton.setLayoutParams(params);
            wordButton.setOnClickListener(view -> {
                // Handle word selection
                view.setBackgroundResource(R.drawable.rectangle_button_selected);

                /*
                Animation animation = new TranslateAnimation(0, 500,0, -500);
                animation.setDuration(1000);
                view.startAnimation(animation);
                 */
            });
            wordGrid.addView(wordButton, params);
        }
    }
}
