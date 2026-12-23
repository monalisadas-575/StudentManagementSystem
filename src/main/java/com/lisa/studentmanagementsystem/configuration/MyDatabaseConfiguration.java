package com.lisa.studentmanagementsystem.configuration;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(escapeCharacter = '*',basePackages = "com.lisa.studentmanagementsystem.repository")
@EntityScan(basePackages = "com.lisa.studentmanagementsystem.model")
public class MyDatabaseConfiguration {
}
