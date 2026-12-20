package com.cfrms.api.modules.catalog;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lists every domain and category, hidden ones included, for admin catalog management.
 */
@Service
public class AdminCatalogQueryUseCase {

	private final DomainRepository domainRepository;
	private final CategoryRepository categoryRepository;
	private final CatalogProperties catalogProperties;

	AdminCatalogQueryUseCase(
		DomainRepository domainRepository,
		CategoryRepository categoryRepository,
		CatalogProperties catalogProperties
	) {
		this.domainRepository = domainRepository;
		this.categoryRepository = categoryRepository;
		this.catalogProperties = catalogProperties;
	}

	@Transactional(readOnly = true)
	public AdminDomainsResponse listDomains() {
		Map<UUID, List<AdminCategoryItem>> categoriesByDomain = categoryRepository.findAllByOrderByCodeAsc()
			.stream()
			.collect(Collectors.groupingBy(
				CategoryEntity::getDomainId,
				Collectors.mapping(
					category -> new AdminCategoryItem(
						category.getId(),
						category.getCode(),
						category.getName(),
						category.getHiddenAt()
					),
					Collectors.toList()
				)
			));
		String pilotDomainCode = catalogProperties.pilotDomainCode();
		List<AdminDomainItem> items = domainRepository.findAllByOrderByCodeAsc()
			.stream()
			.map(domain -> new AdminDomainItem(
				domain.getId(),
				domain.getCode(),
				domain.getName(),
				domain.getCode().equals(pilotDomainCode),
				domain.getHiddenAt(),
				categoriesByDomain.getOrDefault(domain.getId(), List.of())
			))
			.toList();
		return new AdminDomainsResponse(items);
	}
}
