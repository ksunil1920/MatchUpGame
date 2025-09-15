package com.example.matchqagame;

public class MatchingGameItem {
    final int pairId; // Unique ID for the Q&A pair (e.g., 0 for Q0/A0)
    final String question;
    final String correctAnswer;
    final int colorRes;
    boolean isMatched = false;

    public MatchingGameItem(int pairId, String question, String correctAnswer, int colorRes) {
        this.pairId = pairId;
        this.question = question;
        this.correctAnswer = correctAnswer;
        this.colorRes = colorRes;
    }

}
