package com.tvsconsultancy.problemfirstai.sentiment;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SentimentNodesTest {

    @Mock
    ChatLanguageModel model;

    @Test
    void analyzeSentiment_parsesHappyLabel() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("happy")));
        SentimentNodes nodes = new SentimentNodes(model);

        SentimentState result = nodes.analyzeSentiment(SentimentState.ofInput("Great day!"));

        assertEquals(Sentiment.HAPPY, result.sentiment());
        assertEquals("Great day!", result.userInput());
    }

    @Test
    void analyzeSentiment_normalisesCaseAndWhitespace() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("  SAD  ")));
        SentimentNodes nodes = new SentimentNodes(model);

        SentimentState result = nodes.analyzeSentiment(SentimentState.ofInput("Tough week"));

        assertEquals(Sentiment.SAD, result.sentiment());
    }

    @Test
    void analyzeSentiment_rejectsUnknownLabel() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("angry")));
        SentimentNodes nodes = new SentimentNodes(model);

        assertThrows(IllegalArgumentException.class,
                () -> nodes.analyzeSentiment(SentimentState.ofInput("anything")));
    }

    @Test
    void happyRoute_usesHappyPromptAndStoresResponse() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("Wonderful! So glad to hear it.")));
        SentimentNodes nodes = new SentimentNodes(model);

        SentimentState input = SentimentState.ofInput("I got the job!").withSentiment(Sentiment.HAPPY);
        SentimentState result = nodes.happyRoute(input);

        assertEquals("Wonderful! So glad to hear it.", result.response());

        ArgumentCaptor<ChatMessage> sysCap = ArgumentCaptor.forClass(ChatMessage.class);
        ArgumentCaptor<ChatMessage> userCap = ArgumentCaptor.forClass(ChatMessage.class);
        verify(model).generate(sysCap.capture(), userCap.capture());
        assertThat(((SystemMessage) sysCap.getValue()).text()).contains("happy");
        assertThat(((UserMessage) userCap.getValue()).singleText()).isEqualTo("I got the job!");
    }

    @Test
    void sadRoute_usesSadPromptAndStoresResponse() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("I hear you. That's hard.")));
        SentimentNodes nodes = new SentimentNodes(model);

        SentimentState input = SentimentState.ofInput("Lost my keys").withSentiment(Sentiment.SAD);
        SentimentState result = nodes.sadRoute(input);

        assertEquals("I hear you. That's hard.", result.response());

        ArgumentCaptor<ChatMessage> sysCap = ArgumentCaptor.forClass(ChatMessage.class);
        verify(model).generate(sysCap.capture(), any(ChatMessage.class));
        assertThat(((SystemMessage) sysCap.getValue()).text()).contains("sad");
    }

    @Test
    void sentimentFromLabel_handlesAllValues() {
        assertEquals(Sentiment.HAPPY, Sentiment.fromLabel("happy"));
        assertEquals(Sentiment.SAD, Sentiment.fromLabel("SAD"));
        assertEquals(Sentiment.HAPPY, Sentiment.fromLabel(" happy "));
        assertThrows(IllegalArgumentException.class, () -> Sentiment.fromLabel(null));
        assertThrows(IllegalArgumentException.class, () -> Sentiment.fromLabel("confused"));
    }

    @Test
    void sentimentState_immutableUpdates() {
        SentimentState s = SentimentState.ofInput("hi");
        SentimentState s2 = s.withSentiment(Sentiment.HAPPY);
        SentimentState s3 = s2.withResponse("yo");

        assertThat(s.sentiment()).isNull();
        assertThat(s2.sentiment()).isEqualTo(Sentiment.HAPPY);
        assertThat(s3.response()).isEqualTo("yo");
        assertThat(List.of(s, s2, s3)).extracting(SentimentState::userInput).containsOnly("hi");
    }
}
