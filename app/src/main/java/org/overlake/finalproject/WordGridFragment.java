package org.overlake.finalproject;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;

import androidx.fragment.app.Fragment;

import org.overlake.finalproject.databinding.FragmentWordGridBinding;

public class WordGridFragment extends Fragment {
    private Game game;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        FragmentWordGridBinding binding = FragmentWordGridBinding.inflate(inflater);

        GridLayout wordGrid = binding.wordGrid;

        game = new Game(wordGrid, new String[]{
                "ORDERLY\nCLEAN, NEAT, TIDY, TRIM",
                "AUGMENTATIVE PREFIXES\nHYPER, SUPER, UBER, ULTRA",
                "BECOME LARGER\nBALLOON, MUSHROOM, SNOWBALL, SWELL",
                "ITEMS IN CLASSIC KIDS' GAMES\nDOMINO, JACK, MARBLE, STICK"
        });

        binding.deselect.setOnClickListener(v -> game.deselectAll());
        binding.shuffle.setOnClickListener(v -> game.shuffle());
        binding.submit.setOnClickListener(v -> game.submit());

        game.setupGrid(wordGrid);
        return binding.getRoot();
    }
}
