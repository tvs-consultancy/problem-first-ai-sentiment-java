package com.tvsconsultancy.problemfirstai.sentiment;

public record SentimentState(String userInput, Sentiment sentiment, String response) {

    public static SentimentState ofInput(String userInput) {
        return new SentimentState(userInput, null, null);
    }

    public SentimentState withSentiment(Sentiment newSentiment) {
        return new SentimentState(userInput, newSentiment, response);
    }

    public SentimentState withResponse(String newResponse) {
        return new SentimentState(userInput, sentiment, newResponse);
    }
}
