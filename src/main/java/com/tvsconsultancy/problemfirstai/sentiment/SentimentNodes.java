package com.tvsconsultancy.problemfirstai.sentiment;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.util.Map;

public class SentimentNodes {

    private static final String CLASSIFY_PROMPT =
            "Classify the sentiment of the following text. " +
            "Reply with exactly one word: \"happy\" or \"sad\". " +
            "No punctuation, no explanation.";

    private static final Map<Sentiment, String> RESPONSE_PROMPTS = Map.of(
            Sentiment.HAPPY,
            "The user is feeling happy. Craft an enthusiastic, celebratory response " +
                    "that matches and amplifies their joyful energy. Keep it warm and genuine.",
            Sentiment.SAD,
            "The user is feeling sad. Craft a warm, empathetic, comforting response " +
                    "that acknowledges their feelings and offers gentle support."
    );

    private final ChatLanguageModel model;

    public SentimentNodes(ChatLanguageModel model) {
        this.model = model;
    }

    public static SentimentNodes withDefaultModel(String apiKey) {
        ChatLanguageModel model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gpt-4o-mini-2024-07-18")
                .build();
        return new SentimentNodes(model);
    }

    public SentimentState analyzeSentiment(SentimentState state) {
        String raw = model.generate(
                SystemMessage.from(CLASSIFY_PROMPT),
                UserMessage.from(state.userInput())
        ).content().text();
        return state.withSentiment(Sentiment.fromLabel(raw));
    }

    public SentimentState happyRoute(SentimentState state) {
        return craftResponse(state, Sentiment.HAPPY);
    }

    public SentimentState sadRoute(SentimentState state) {
        return craftResponse(state, Sentiment.SAD);
    }

    private SentimentState craftResponse(SentimentState state, Sentiment sentiment) {
        String text = model.generate(
                SystemMessage.from(RESPONSE_PROMPTS.get(sentiment)),
                UserMessage.from(state.userInput())
        ).content().text();
        return state.withResponse(text);
    }
}
