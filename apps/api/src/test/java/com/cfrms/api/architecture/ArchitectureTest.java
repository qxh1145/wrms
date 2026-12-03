package com.cfrms.api.architecture;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

/**
 * Enforces WRMS/CFRMS backend architecture boundaries on production classes in {@code com.cfrms.api}
 * (Story 0.5, R1, AD-2, AD-27, Consistency Conventions).
 */
class ArchitectureTest {

	private static JavaClasses productionClasses;
	private static ArchitectureRules rules;

	@BeforeAll
	static void importProductionClasses() {
		productionClasses = new ClassFileImporter()
			.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
			.importPackages("com.cfrms.api");
		rules = ArchitectureRules.forProduction();
	}

	@Test
	void featureModulesMustNotDependOnEachOther() {
		rules.featureModulesMustNotDependOnEachOther().check(productionClasses);
	}

	@Test
	void coreMustNotDependOnModulesIntegrationsOrJobs() {
		rules.coreMustNotDependOnModulesIntegrationsOrJobs().check(productionClasses);
	}

	@Test
	void integrationsMustNotDependOnModulesOrJobs() {
		rules.integrationsMustNotDependOnModulesOrJobs().check(productionClasses);
	}

	@Test
	void modulesMustNotDependOnJobs() {
		rules.modulesMustNotDependOnJobs().check(productionClasses);
	}

	@Test
	void entitiesMustOnlyBeAccessedWithinOwnerPackage() {
		rules.entitiesMustOnlyBeAccessedWithinOwnerPackage().check(productionClasses);
	}

	@Test
	void repositoriesMustOnlyBeAccessedWithinOwnerPackage() {
		rules.repositoriesMustOnlyBeAccessedWithinOwnerPackage().check(productionClasses);
	}

	@Test
	void controllersMustNotReturnEntities() {
		rules.controllersMustNotReturnEntities().check(productionClasses);
	}

	@Test
	void controllersMustOnlyReturnDtosOfOwnPrefix() {
		rules.controllersMustOnlyReturnDtosOfOwnPrefix().check(productionClasses);
	}

	@Test
	void dtoSimpleNamesMustBeUnique() {
		rules.dtoSimpleNamesMustBeUnique().check(productionClasses);
	}

	@Test
	void dtosMustBeTopLevelClasses() {
		rules.dtosMustBeTopLevelClasses().check(productionClasses);
	}

	@Test
	void transactionalMustNotBePlacedOnControllersOrScheduledMethods() {
		rules.transactionalMustNotBePlacedOnControllersOrScheduledMethods().check(productionClasses);
	}

	@Test
	void transactionalPlacementMustFollowUseCaseAndCoreMandatoryRules() {
		rules.transactionalPlacementMustFollowUseCaseAndCoreMandatoryRules().check(productionClasses);
	}

	@Test
	void forbiddenTransactionalAttributesMustNotBeUsed() {
		rules.forbiddenTransactionalAttributesMustNotBeUsed().check(productionClasses);
	}

	@Test
	void springEventsAndAsyncMustNotBeUsed() {
		rules.springEventsAndAsyncMustNotBeUsed().check(productionClasses);
	}

	@Test
	void forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed() {
		rules.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed().check(productionClasses);
	}

	@Test
	void forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts() {
		rules.forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts().check(productionClasses);
	}
}
