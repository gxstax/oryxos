package io.oryxos.provider.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import io.oryxos.core.provider.LlmCallAuditRecorder;
import io.oryxos.provider.ProviderService;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

/** Creates the explicit provider-name to ChatModel mapping. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ProviderProperties.class)
public class ProviderConfiguration {

  @Bean("oryxProviderModels")
  Map<String, ChatModel> providerModels(ProviderProperties properties) {
    Map<String, ChatModel> models = new LinkedHashMap<>();
    for (ProviderProperties.ProviderConnection connection : properties.providers()) {
      String name = requireText(connection.name(), "provider name");
      if (models.containsKey(name)) {
        throw new IllegalArgumentException("Duplicate provider name: " + name);
      }
      String type = requireText(connection.type(), "provider type").toLowerCase(Locale.ROOT);
      if (!"dashscope".equals(type)) {
        throw new IllegalArgumentException("Unsupported provider type: " + connection.type());
      }
      String apiKey = requireText(connection.apiKey(), "provider apiKey");
      DashScopeApi.Builder apiBuilder = DashScopeApi.builder().apiKey(apiKey);
      if (connection.baseUrl() != null) {
        apiBuilder.baseUrl(connection.baseUrl().toString());
      }
      ChatModel model =
          DashScopeChatModel.builder()
              .dashScopeApi(apiBuilder.build())
              .defaultOptions(DashScopeChatOptions.builder().build())
              .retryTemplate(RetryTemplate.builder().maxAttempts(1).build())
              .build();
      models.put(name, model);
    }
    return Map.copyOf(models);
  }

  @Bean
  ProviderService providerService(
      @Qualifier("oryxProviderModels") Map<String, ChatModel> providerModels,
      LlmCallAuditRecorder auditRecorder) {
    return new ProviderService(providerModels, auditRecorder);
  }

  private static String requireText(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
    return value;
  }
}
