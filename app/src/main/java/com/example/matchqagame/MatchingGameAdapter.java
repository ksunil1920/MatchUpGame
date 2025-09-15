package com.example.matchqagame;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchingGameAdapter extends RecyclerView.Adapter<MatchingGameAdapter.MatchingViewHolder> {
    public interface OnItemMatchedListener {
        void onItemMatched(boolean isGameComplete);
        void onIncorrectMatch();
    }

    // --- State Properties ---
    private final List<MatchingGameItem> questionItems;
    private final List<MatchingGameItem> answerItems;
    private final OnItemMatchedListener listener;

    private MatchingGameItem selectedItem = null;
    private boolean isQuestionSelected = false;
    // This will hold the adapter position of the answer card that was incorrectly matched
    private int incorrectAnswerPosition = -1;

    public MatchingGameAdapter(List<MatchingGameItem> items, OnItemMatchedListener listener) {
        this.questionItems = items;
        this.listener = listener;
        this.answerItems = new ArrayList<>(items);
        Collections.shuffle(this.answerItems);
    }

    @NonNull
    @Override
    public MatchingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_matching_game, parent, false);
        return new MatchingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchingViewHolder holder, int position) {
        MatchingGameItem question = questionItems.get(position);
        MatchingGameItem answer = answerItems.get(position);
        holder.bind(question, answer);
    }

    @Override
    public int getItemCount() {
        return questionItems.size();
    }


    private void checkForMatch(MatchingGameItem clickedItem, boolean isClickedItemQuestion, int clickedPosition) {
        if (selectedItem == null || isQuestionSelected == isClickedItemQuestion) return;

        MatchingGameItem question = isQuestionSelected ? selectedItem : clickedItem;
        MatchingGameItem answer = isQuestionSelected ? clickedItem : selectedItem;

        if (question.pairId == answer.pairId) { // CORRECT MATCH
            question.isMatched = true;
            answer.isMatched = true;
            listener.onItemMatched(isGameComplete());
        } else { // INCORRECT MATCH
            // Set the position of the incorrectly clicked answer card
            incorrectAnswerPosition = isQuestionSelected ? clickedPosition : findRowIndexOfAnswer(clickedItem);
            listener.onIncorrectMatch();
            // Use a Handler to reset the incorrect state after a short delay
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                int positionToClear = incorrectAnswerPosition;
                incorrectAnswerPosition = -1;
                // Notify only the item that needs its incorrect state removed
                if (positionToClear != -1) {
                    notifyItemChanged(positionToClear);
                }
            }, 1000); // 1 second delay
        }

        // --- Update UI for both items involved in the match attempt ---
        int questionPosToUpdate = questionItems.indexOf(question);
        int answerRowToUpdate = findRowIndexOfAnswer(answer);

        // Reset the selection state
        resetSelection();

        // Notify adapter to re-bind the affected views
        notifyItemChanged(questionPosToUpdate);
        if (answerRowToUpdate != -1) {
            notifyItemChanged(answerRowToUpdate);
        }
    }

    private void resetSelection() {
        if (selectedItem == null) return;
        // Find the position of the item that was selected to remove its highlight
        int positionToUpdate;
        if (isQuestionSelected) {
            positionToUpdate = questionItems.indexOf(selectedItem);
        } else {
            positionToUpdate = findRowIndexOfAnswer(selectedItem);
        }
        selectedItem = null;
        if (positionToUpdate != -1) {
            notifyItemChanged(positionToUpdate);
        }
    }

    private int findRowIndexOfAnswer(MatchingGameItem answer) {
        for (int i = 0; i < answerItems.size(); i++) {
            if (answerItems.get(i).pairId == answer.pairId) {
                return i;
            }
        }
        return -1;
    }

    public boolean isGameComplete() {
        for (MatchingGameItem item : questionItems) {
            if (!item.isMatched) return false;
        }
        return true;
    }


    class MatchingViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView questionCard, answerCard;
        TextView questionText, answerText;
        ImageView questionCorrectIcon, answerCorrectIcon, answerIncorrectIcon;
        Context context;

        MatchingViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            // Find all the views by their IDs from item_matching_game.xml
            questionCard = itemView.findViewById(R.id.question_card);
            questionText = itemView.findViewById(R.id.question_text);
            questionCorrectIcon = itemView.findViewById(R.id.question_correct_icon);

            answerCard = itemView.findViewById(R.id.answer_card);
            answerText = itemView.findViewById(R.id.answer_text);
            answerCorrectIcon = itemView.findViewById(R.id.answer_correct_icon);
            answerIncorrectIcon = itemView.findViewById(R.id.answer_incorrect_icon);
        }

        void bind(final MatchingGameItem questionItem, final MatchingGameItem answerItem) {
            // --- Bind Question ---
            questionText.setText(questionItem.question);
            questionCard.setCardBackgroundColor(ContextCompat.getColor(context, questionItem.colorRes));

            if (questionItem.isMatched) {
                // If matched, hide text and show the correct icon
                questionText.setVisibility(View.INVISIBLE);
                questionCorrectIcon.setVisibility(View.VISIBLE);
                questionCard.setStrokeWidth(0);
            } else {
                // If not matched, show text and hide the icon
                questionText.setVisibility(View.VISIBLE);
                questionCorrectIcon.setVisibility(View.GONE);
                // Highlight with a stroke if this item is selected
                boolean isThisQuestionSelected = selectedItem != null && isQuestionSelected && selectedItem.pairId == questionItem.pairId;
                questionCard.setStrokeWidth(isThisQuestionSelected ? 8 : 0);
                questionCard.setStrokeColor(Color.BLACK);
            }

            // --- Bind Answer ---
            answerText.setText(answerItem.correctAnswer);

            if (answerItem.isMatched) {
                // If matched, set the color, hide text, and show correct icon
                answerCard.setCardBackgroundColor(ContextCompat.getColor(context, answerItem.colorRes));
                answerText.setVisibility(View.INVISIBLE);
                answerCorrectIcon.setVisibility(View.VISIBLE);
                answerIncorrectIcon.setVisibility(View.GONE);
                answerCard.setStrokeWidth(0);
            } else {
                // If not matched, set default state
                answerCorrectIcon.setVisibility(View.GONE);
                answerCard.setCardBackgroundColor(ContextCompat.getColor(context, R.color.game_answer_default_background));
                answerText.setTextColor(ContextCompat.getColor(context, R.color.game_answer_default_text));

                // Check if this card should show the "incorrect" state
                if (getAdapterPosition() == incorrectAnswerPosition) {
                    answerCard.setCardBackgroundColor(Color.RED); // Show red background
                    answerText.setVisibility(View.INVISIBLE);
                    answerIncorrectIcon.setVisibility(View.VISIBLE);
                } else {
                    answerText.setVisibility(View.VISIBLE);
                    answerIncorrectIcon.setVisibility(View.GONE);
                }

                // Highlight with a stroke if this item is selected
                boolean isThisAnswerSelected = selectedItem != null && !isQuestionSelected && selectedItem.pairId == answerItem.pairId;
                answerCard.setStrokeWidth(isThisAnswerSelected ? 8 : 0);
                answerCard.setStrokeColor(Color.BLACK);
            }


            // --- Click Listeners ---
            questionCard.setOnClickListener(v -> {
                if (questionItem.isMatched) return;

                if (selectedItem != null && !isQuestionSelected) {
                    checkForMatch(questionItem, true, getAdapterPosition());
                } else {
                    resetSelection();
                    selectedItem = questionItem;
                    isQuestionSelected = true;
                    notifyItemChanged(getAdapterPosition());
                }
            });

            answerCard.setOnClickListener(v -> {
                if (answerItem.isMatched || getAdapterPosition() == incorrectAnswerPosition) return;

                if (selectedItem != null && isQuestionSelected) {
                    checkForMatch(answerItem, false, getAdapterPosition());
                } else {
                    resetSelection();
                    selectedItem = answerItem;
                    isQuestionSelected = false;
                    notifyItemChanged(getAdapterPosition());
                }
            });
        }
    }
}