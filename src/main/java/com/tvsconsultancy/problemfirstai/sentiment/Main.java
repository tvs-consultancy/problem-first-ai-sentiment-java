package com.tvsconsultancy.problemfirstai.sentiment;

import io.github.cdimascio.dotenv.Dotenv;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public final class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        String openAiKey = require(dotenv, "OPENAI_API_KEY");
        String arizeEndpoint = dotenv.get("ARIZE_COLLECTOR_ENDPOINT");
        String arizeApiKey = dotenv.get("ARIZE_API_KEY");
        String arizeSpaceId = dotenv.get("ARIZE_SPACE_ID");

        if (arizeEndpoint != null && arizeApiKey != null && arizeSpaceId != null) {
            Tracing.setup(arizeEndpoint, arizeApiKey, arizeSpaceId);
        } else {
            LOG.warning("Arize tracing disabled: ARIZE_COLLECTOR_ENDPOINT / ARIZE_API_KEY / ARIZE_SPACE_ID not all set.");
        }

        SentimentGraph graph = new SentimentGraph(SentimentNodes.withDefaultModel(openAiKey));

        System.out.print("Enter your message: ");
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String userInput = reader.readLine();
        if (userInput == null || userInput.isBlank()) {
            System.out.println("No input provided.");
            return;
        }

        SentimentState result = graph.invoke(userInput.strip());

        System.out.println();
        System.out.println("Sentiment: " + result.sentiment().label());
        System.out.println();
        System.out.println("Response:");
        System.out.println(result.response());
    }

    private static String require(Dotenv dotenv, String key) {
        String value = dotenv.get(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required env var: " + key);
        }
        return value;
    }
}
