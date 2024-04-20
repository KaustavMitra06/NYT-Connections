package org.overlake.finalproject;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.connections_game_host);

        Thread.setDefaultUncaughtExceptionHandler((paramThread, paramThrowable) -> {
            String s = Arrays.toString(paramThrowable.getStackTrace());
            System.out.println(s);
        });

        // When back pressed, navigate to the landing fragment.
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // https://stackoverflow.com/a/63490692 shows how to get to the NavController.
                NavHostFragment fragment = (NavHostFragment) getSupportFragmentManager().
                        findFragmentById(R.id.fragment_container_view);
                assert fragment != null;
                NavController controller = fragment.getNavController();
                controller.clearBackStack(R.id.landingFragment);
                controller.navigate(R.id.landingFragment);
            }
        };
        getOnBackPressedDispatcher().addCallback(callback);
    }
}