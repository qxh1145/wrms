package com.cfrms.api.modules.accounts;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(InitialAdminProperties.class)
public class AccountsConfiguration {
}
