package com.clouddocs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CloudDocsApplication {
  public static void main(String[] args) {
    SpringApplication.run(CloudDocsApplication.class, args);
  }
}
