package edu.hcmute.brewskill.practice.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PracticeMediaProperties.class)
public class PracticeMediaConfiguration {}
