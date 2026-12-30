package com.cfrms.api.core.settings;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ DeploymentConfigProperties.class, MapsClientProperties.class })
public class SettingsConfiguration {
}
