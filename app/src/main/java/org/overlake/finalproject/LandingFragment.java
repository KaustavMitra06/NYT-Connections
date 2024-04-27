package org.overlake.finalproject;

import static androidx.navigation.Navigation.findNavController;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import org.overlake.finalproject.databinding.FragmentLandingBinding;


/**
 * Fragment that introduces the players on the rules of the game.
 */
public class LandingFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        FragmentLandingBinding binding = FragmentLandingBinding.inflate(inflater);

        binding.start.setOnClickListener(v -> findNavController(v)
                .navigate(binding.switchMultiPlayer.isChecked() ?
                        LandingFragmentDirections.actionLandingFragmentToMultiUserFragment(binding.switchTimer.isChecked()) :
                        LandingFragmentDirections.actionLandingFragmentToSingleUserFragment(binding.switchTimer.isChecked())
                )
        );

        return binding.getRoot();
    }
}