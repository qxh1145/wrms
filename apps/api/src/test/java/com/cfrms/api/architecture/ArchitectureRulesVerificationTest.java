package com.cfrms.api.architecture;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Positive and negative verification suite proving every ArchUnit rule in {@link ArchitectureRules}
 * allows compliant code and fails on every forbidden pattern.
 */
class ArchitectureRulesVerificationTest {

	private static final ClassFileImporter IMPORTER = new ClassFileImporter();

	@Test
	void validArchitecturePassesAllRules() {
		String basePkg = "com.cfrms.archfixtures.valid";
		JavaClasses classes = IMPORTER.importPackages(basePkg);
		ArchitectureRules rules = ArchitectureRules.forBasePackage(basePkg);

		for (ArchRule rule : allRules(rules)) {
			rule.check(classes);
		}
	}

	@Test
	void rejectsFeatureModuleImportingAnotherFeatureModule() {
		String basePkg = "com.cfrms.archfixtures.bad.moddep";
		JavaClasses classes = IMPORTER.importPackages(basePkg);
		ArchitectureRules rules = ArchitectureRules.forBasePackage(basePkg);

		assertThrows(AssertionError.class, () -> rules.featureModulesMustNotDependOnEachOther().check(classes));
	}

	@Test
	void rejectsCoreImportingModulesIntegrationsOrJobs() {
		assertRuleFails("com.cfrms.archfixtures.bad.coremod",
			r -> r.coreMustNotDependOnModulesIntegrationsOrJobs());
		assertRuleFails("com.cfrms.archfixtures.bad.coreint",
			r -> r.coreMustNotDependOnModulesIntegrationsOrJobs());
		assertRuleFails("com.cfrms.archfixtures.bad.corejobs",
			r -> r.coreMustNotDependOnModulesIntegrationsOrJobs());
	}

	@Test
	void rejectsEntityUsedOutsideOwnerPackage() {
		assertRuleFails("com.cfrms.archfixtures.bad.entityleak",
			r -> r.entitiesMustOnlyBeAccessedWithinOwnerPackage());
	}

	@Test
	void rejectsRepositoryUsedOutsideOwnerPackage() {
		assertRuleFails("com.cfrms.archfixtures.bad.repoleak",
			r -> r.repositoriesMustOnlyBeAccessedWithinOwnerPackage());
	}

	@Test
	void rejectsControllerReturningEntity() {
		assertRuleFails("com.cfrms.archfixtures.bad.ctrlentity",
			r -> r.controllersMustNotReturnEntities());
	}

	@Test
	void rejectsControllerReturningWrongPrefixOrUnprefixedOrAudienceFromShared() {
		assertRuleFails("com.cfrms.archfixtures.bad.ctrlwrongprefix",
			r -> r.controllersMustOnlyReturnDtosOfOwnPrefix());
		assertRuleFails("com.cfrms.archfixtures.bad.ctrlunprefixed",
			r -> r.controllersMustOnlyReturnDtosOfOwnPrefix());
		assertRuleFails("com.cfrms.archfixtures.bad.ctrlsharedaudience",
			r -> r.controllersMustOnlyReturnDtosOfOwnPrefix());
	}

	@Test
	void rejectsDuplicateDtoSimpleNames() {
		assertRuleFails("com.cfrms.archfixtures.bad.dupdto",
			r -> r.dtoSimpleNamesMustBeUnique());
	}

	@Test
	void rejectsNestedDtos() {
		assertRuleFails("com.cfrms.archfixtures.bad.nesteddto",
			r -> r.dtosMustBeTopLevelClasses());
		assertRuleFails("com.cfrms.archfixtures.bad.nestedreturned",
			r -> r.dtosMustBeTopLevelClasses());
	}

	@Test
	void rejectsInvalidTransactionalPlacement() {
		assertRuleFails("com.cfrms.archfixtures.bad.txnonusecase",
			r -> r.transactionalPlacementMustFollowUseCaseAndCoreMandatoryRules());
		assertRuleFails("com.cfrms.archfixtures.bad.txmandatoryoutside",
			r -> r.transactionalPlacementMustFollowUseCaseAndCoreMandatoryRules());
		assertRuleFails("com.cfrms.archfixtures.bad.txctrlclass",
			r -> r.transactionalMustNotBePlacedOnControllersOrScheduledMethods());
		assertRuleFails("com.cfrms.archfixtures.bad.txctrlmethod",
			r -> r.transactionalMustNotBePlacedOnControllersOrScheduledMethods());
		assertRuleFails("com.cfrms.archfixtures.bad.txscheduled",
			r -> r.transactionalMustNotBePlacedOnControllersOrScheduledMethods());
		assertRuleFails("com.cfrms.archfixtures.bad.txscheduledclass",
			r -> r.transactionalMustNotBePlacedOnControllersOrScheduledMethods());
	}

	@Test
	void rejectsForbiddenTransactionalAttributes() {
		assertRuleFails("com.cfrms.archfixtures.bad.txrequiresnew",
			r -> r.forbiddenTransactionalAttributesMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.txnorollback",
			r -> r.forbiddenTransactionalAttributesMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.txnorollbackname",
			r -> r.forbiddenTransactionalAttributesMustNotBeUsed());
	}

	@Test
	void rejectsAsyncAndSpringApplicationEvents() {
		assertRuleFails("com.cfrms.archfixtures.bad.async",
			r -> r.springEventsAndAsyncMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.springevents",
			r -> r.springEventsAndAsyncMustNotBeUsed());
	}

	@Test
	void rejectsForbiddenJpaAnnotationsAndCascadeRemoveOrOrphanRemoval() {
		assertRuleFails("com.cfrms.archfixtures.bad.jpasoftdelete",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.jpasqlrestriction",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.jpafilter",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.jpaversion",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.jpacascaderemove",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.jpacascadeall",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
		assertRuleFails("com.cfrms.archfixtures.bad.jpaorphan",
			r -> r.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed());
	}

	@Test
	void rejectsForbiddenDateTimeTypesInEntitiesDtosAndAiContracts() {
		assertRuleFails("com.cfrms.archfixtures.bad.datetimeentity",
			r -> r.forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts());
		assertRuleFails("com.cfrms.archfixtures.bad.datetimedto",
			r -> r.forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts());
		assertRuleFails("com.cfrms.archfixtures.bad.datetimeutil",
			r -> r.forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts());
		assertRuleFails("com.cfrms.archfixtures.bad.datetimeai",
			r -> r.forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts());
	}

	private static void assertRuleFails(String basePkg, java.util.function.Function<ArchitectureRules, ArchRule> ruleFn) {
		JavaClasses classes = IMPORTER.importPackages(basePkg);
		ArchitectureRules rules = ArchitectureRules.forBasePackage(basePkg);
		ArchRule rule = ruleFn.apply(rules);
		assertThrows(AssertionError.class, () -> rule.check(classes),
			"Expected rule [" + rule.getDescription() + "] to fail for " + basePkg);
	}

	private static List<ArchRule> allRules(ArchitectureRules rules) {
		return List.of(
			rules.featureModulesMustNotDependOnEachOther(),
			rules.coreMustNotDependOnModulesIntegrationsOrJobs(),
			rules.integrationsMustNotDependOnModulesOrJobs(),
			rules.modulesMustNotDependOnJobs(),
			rules.entitiesMustOnlyBeAccessedWithinOwnerPackage(),
			rules.repositoriesMustOnlyBeAccessedWithinOwnerPackage(),
			rules.controllersMustNotReturnEntities(),
			rules.controllersMustOnlyReturnDtosOfOwnPrefix(),
			rules.dtoSimpleNamesMustBeUnique(),
			rules.dtosMustBeTopLevelClasses(),
			rules.transactionalMustNotBePlacedOnControllersOrScheduledMethods(),
			rules.transactionalPlacementMustFollowUseCaseAndCoreMandatoryRules(),
			rules.forbiddenTransactionalAttributesMustNotBeUsed(),
			rules.springEventsAndAsyncMustNotBeUsed(),
			rules.forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed(),
			rules.forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts()
		);
	}
}
