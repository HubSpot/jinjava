package com.hubspot.jinjava;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class SparkChatTemplateTest {

  private static final String PROMPT = "What is the capital of New York, USA?";

  @Test
  public void matchesPythonSparkDefaultsAndReasoningEfforts() throws IOException {
    String template;
    try (
      InputStream stream = getClass().getResourceAsStream("/spark_chat_template.jinja")
    ) {
      if (stream == null) {
        throw new IOException("Missing Spark chat template test resource");
      }
      template = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }

    Map<String, Object> base = new HashMap<>();
    base.put("messages", List.of(Map.of("role", "user", "content", PROMPT)));
    base.put("add_generation_prompt", true);

    String pythonHigh =
      "<｜start▁of▁sentence｜><|System|>\n" +
      "you are a helpful assistant.\n" +
      "`thinking_effort` guides on how much to think in your thinking channel " +
      "(not including the response channel), supported values include `low` and `high`.\n" +
      "Now the system is invoked with `thinking_effort=high`." +
      "<｜end▁of▁sentence｜><｜start▁of▁sentence｜><|User|>" +
      PROMPT +
      "<｜end▁of▁sentence｜><｜start▁of▁sentence｜><|Bot|><think>";
    String pythonLow = pythonHigh.replace("thinking_effort=high", "thinking_effort=low");

    Map<String, Object> high = new HashMap<>(base);
    high.put("enable_thinking", true);
    high.put("reasoning_effort", "high");
    Map<String, Object> low = new HashMap<>(base);
    low.put("enable_thinking", true);
    low.put("reasoning_effort", "low");

    assertThat(new Jinjava().render(template, high)).isEqualTo(pythonHigh);
    assertThat(new Jinjava().render(template, low)).isEqualTo(pythonLow);
    assertThat(new Jinjava().render(template, base)).isEqualTo(pythonHigh);
  }
}
