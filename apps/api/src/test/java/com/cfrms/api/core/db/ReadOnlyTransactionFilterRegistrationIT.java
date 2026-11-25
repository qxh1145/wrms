package com.cfrms.api.core.db;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;

import com.cfrms.api.TestcontainersConfiguration;

import jakarta.servlet.Filter;

/**
 * Proves AD-27 rule 5: the read-only filter is a Spring bean for Security injection but
 * is not actively registered with the servlet container.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ReadOnlyTransactionFilterRegistrationIT {

	@Autowired
	private ReadOnlyTransactionFilter readOnlyTransactionFilter;

	@Autowired
	private List<FilterRegistrationBean<?>> filterRegistrationBeans;

	@Autowired
	private List<SecurityFilterChain> securityFilterChains;

	@Autowired
	private FilterChainProxy filterChainProxy;

	@Test
	void servletRegistrationForReadOnlyFilterIsDisabled() {
		List<FilterRegistrationBean<?>> matching = filterRegistrationBeans.stream()
			.filter(bean -> bean.getFilter() == readOnlyTransactionFilter
				|| (bean.getFilter() != null
					&& bean.getFilter().getClass().equals(ReadOnlyTransactionFilter.class)))
			.toList();

		assertThat(matching)
			.as("exactly one FilterRegistrationBean must wrap the read-only filter")
			.hasSize(1);
		assertThat(matching.getFirst().isEnabled())
			.as("servlet registration must be disabled (security-chain only)")
			.isFalse();
	}

	@Test
	void securityChainContainsReadOnlyFilterExactlyOnce() {
		long occurrences = securityFilterChains.stream()
			.flatMap(chain -> chain.getFilters().stream())
			.filter(filter -> filter instanceof ReadOnlyTransactionFilter)
			.count();
		assertThat(occurrences).isEqualTo(1L);

		List<Filter> proxyFilters = filterChainProxy.getFilterChains().stream()
			.flatMap(chain -> chain.getFilters().stream())
			.filter(filter -> filter instanceof ReadOnlyTransactionFilter)
			.toList();
		assertThat(proxyFilters).hasSize(1);
		assertThat(proxyFilters.getFirst()).isSameAs(readOnlyTransactionFilter);
	}
}
