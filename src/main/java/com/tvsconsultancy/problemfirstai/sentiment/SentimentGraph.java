package com.tvsconsultancy.problemfirstai.sentiment;

public class SentimentGraph {

    private final SentimentNodes nodes;

    public SentimentGraph(SentimentNodes nodes) {
        this.nodes = nodes;
    }

    public SentimentState invoke(String userInput) {
        SentimentState classified = nodes.analyzeSentiment(SentimentState.ofInput(userInput));
        return switch (classified.sentiment()) {
            case HAPPY -> nodes.happyRoute(classified);
            case SAD -> nodes.sadRoute(classified);
        };
    }
}
