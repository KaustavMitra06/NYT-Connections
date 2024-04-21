package org.overlake.finalproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.overlake.finalproject.databinding.FragmentSingleUserBinding;

public class SingleUserFragment extends BaseFragment {
    @Nullable
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        FragmentSingleUserBinding binding = FragmentSingleUserBinding.inflate(inflater);

        return binding.getRoot();
    }
}
