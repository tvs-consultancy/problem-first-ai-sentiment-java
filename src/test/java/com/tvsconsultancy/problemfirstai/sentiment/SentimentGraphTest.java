package com.tvsconsultancy.problemfirstai.sentiment;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SentimentGraphTest {

    @Mock
    ChatLanguageModel model;

    @Test
    void invoke_routesHappyInputThroughHappyBranch() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("happy")))
                .thenReturn(Response.from(AiMessage.from("Yay! Congratulations!")));

        SentimentGraph graph = new SentimentGraph(new SentimentNodes(model));

        SentimentState result = graph.invoke("I got the job!");

        assertThat(result.userInput()).isEqualTo("I got the job!");
        assertThat(result.sentiment()).isEqualTo(Sentiment.HAPPY);
        assertThat(result.response()).isEqualTo("Yay! Congratulations!");
        verify(model, times(2)).generate(any(ChatMessage.class), any(ChatMessage.class));
    }

    @Test
    void invoke_routesSadInputThroughSadBranch() {
        when(model.generate(any(ChatMessage.class), any(ChatMessage.class)))
                .thenReturn(Response.from(AiMessage.from("sad")))
                .thenReturn(Response.from(AiMessage.from("I'm sorry to hear that.")));

        SentimentGraph graph = new SentimentGraph(new SentimentNodes(model));

        SentimentState result = graph.invoke("Lost my wallet");

        assertThat(result.sentiment()).isEqualTo(Sentiment.SAD);
        assertThat(result.response()).isEqualTo("I'm sorry to hear that.");
        verify(model, times(2)).generate(any(ChatMessage.class), any(ChatMessage.class));
    }
}
