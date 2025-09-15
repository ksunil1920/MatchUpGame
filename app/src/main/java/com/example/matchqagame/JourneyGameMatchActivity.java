package com.example.matchqagame;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Random;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class JourneyGameMatchActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
        private MatchingGameAdapter adapter;
        private List<MatchingGameItem> gameItems;
       // private NavigationBar mNavigationBar;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_journey_game_match);

           // setupNavigationBar();
            setupRecyclerView();
            loadGameData();
        }

      /*  private void setupNavigationBar() {
            mNavigationBar = findViewById(R.id.navigation_bar); // Make sure this ID exists in your layout
            mNavigationBar.setTitle(getString(R.string.matching_game_title)); // Add this string to strings.xml
            mNavigationBar.mLeftAction.setOnClickListener(v -> onBackPressed());
        }*/



        private void setupRecyclerView() {
            recyclerView = findViewById(R.id.matching_game_recycler_view);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        private void loadGameData() {
            // --- This is sample data. You should load this from your JourneyGameController. ---
            /*List<String> questions = Arrays.asList("What is the capital of France?", "Which planet is known as the Red Planet?", "What is the largest mammal?", "What is 2+2?", "Which gas do plants absorb?", "What is H2O?", "Who wrote Hamlet?", "What is the hardest natural substance?", "Which continent is the coldest?");
            List<String> answers = Arrays.asList("Paris", "Mars", "Blue Whale", "4", "Carbon Dioxide", "Water", "Shakespeare", "Diamond", "Antarctica");*/
            List<String> questions = Arrays.asList("What is the capital of France?", "Which planet is known as the Red Planet?", "What is the largest mammal?");
            List<String> answers = Arrays.asList("Paris", "Mars", "Blue Whale");
            // --- End of sample data ---

            gameItems = new ArrayList<>();
            List<Integer> availableColors = getAvailableColors();
            Collections.shuffle(availableColors);

            for (int i = 0; i < questions.size(); i++) {
                int colorRes = getColorRes(i, availableColors);
                gameItems.add(new MatchingGameItem(i, questions.get(i), answers.get(i), colorRes));
            }

            // Shuffle the list to randomize the order of questions presented to the user
            Collections.shuffle(gameItems);

            adapter = new MatchingGameAdapter(gameItems, new MatchingGameAdapter.OnItemMatchedListener() {
                @Override
                public void onItemMatched(boolean isGameComplete) {
                    // This callback now fires ONLY on a correct match.
                    Toast.makeText(JourneyGameMatchActivity.this, "Correct!", Toast.LENGTH_SHORT).show();

                    if (isGameComplete) {
                        // Use a Handler to slightly delay the final message for a better user experience,
                        // allowing the user to see the last green check mark.
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            Toast.makeText(JourneyGameMatchActivity.this, "Congratulations! Game Complete!", Toast.LENGTH_LONG).show();
                            // Here you would navigate to the game result screen
                            // For example: mJourneyGameController.OnGameComplete();
                        }, 500); // 0.5 second delay
                    }
                }

                @Override
                public void onIncorrectMatch() {
                    // This callback fires ONLY on an incorrect match.
                    Toast.makeText(JourneyGameMatchActivity.this, "Try again!", Toast.LENGTH_SHORT).show();

                }
            });
            recyclerView.setHasFixedSize(true);
            recyclerView.setAdapter(adapter);
        }

    private static int getColorRes(int i, List<Integer> availableColors) {
        int colorRes;
        if (i < availableColors.size()) {
            // Assign a distinct color from the shuffled list
            colorRes = availableColors.get(i);
        } else {
            // If we've run out of distinct colors, start reusing them
            // You could also choose to throw an error or handle this differently
            // For example, pick a random color from the original list again:
            // colorRes = availableColors.get(new Random().nextInt(availableColors.size()));
            // Or cycle through the colors:
            colorRes = availableColors.get(i % availableColors.size());

        }
        return colorRes;
    }

    /**
         * Defines the five different colors for the game.
         * @return A list of color resource IDs.
         */
        private List<Integer> getAvailableColors() {
            return Arrays.asList(
                    R.color.game_color_1,
                    R.color.game_color_2,
                    R.color.game_color_3,
                    R.color.game_color_4,
                    R.color.game_color_5
            );
        }

}