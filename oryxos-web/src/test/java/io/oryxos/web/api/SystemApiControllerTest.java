package io.oryxos.web.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.oryxos.web.error.ErrorCode;
import io.oryxos.web.error.GlobalExceptionHandler;
import io.oryxos.web.error.OryxException;
import io.oryxos.web.trace.TraceContext;
import io.oryxos.web.trace.TraceIdFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class SystemApiControllerTest {

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(
                new SystemApiController("oryxos", "test-version"), new FailureController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .addFilters(new TraceIdFilter())
            .build();
  }

  @Test
  void returnsHealthWithTraceId() throws Exception {
    mockMvc
        .perform(get(ApiPaths.V1 + "/health"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(header().exists(TraceContext.HEADER_NAME));
  }

  @Test
  void returnsSystemInfo() throws Exception {
    mockMvc
        .perform(get(ApiPaths.V1 + "/info"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("oryxos"))
        .andExpect(jsonPath("$.version").value("test-version"))
        .andExpect(jsonPath("$.javaVersion").isNumber());
  }

  @Test
  void returnsProblemDetailForKnownFailure() throws Exception {
    mockMvc
        .perform(get(ApiPaths.V1 + "/test-failure"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.type").value("urn:oryxos:problem:not-found"))
        .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"))
        .andExpect(jsonPath("$.traceId").isNotEmpty());
  }

  @RestController
  private static final class FailureController {

    @GetMapping(ApiPaths.V1 + "/test-failure")
    void fail() {
      throw new OryxException(ErrorCode.NOT_FOUND, "Requested test resource was not found");
    }
  }
}
