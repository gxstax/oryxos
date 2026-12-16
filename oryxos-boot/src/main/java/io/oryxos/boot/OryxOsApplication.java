package io.oryxos.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** OryxOS Spring Boot application. */
@SpringBootApplication(scanBasePackages = "io.oryxos")
public class OryxOsApplication {

  /** Starts OryxOS. */
  public static void main(String[] args) {
    SpringApplication.run(OryxOsApplication.class, args);
  }
}
