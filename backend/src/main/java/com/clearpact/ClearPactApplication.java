/**
 * @author Kumar.Kunal
 * File: ClearPactApplication.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ClearPactApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClearPactApplication.class, args);
    }
}
