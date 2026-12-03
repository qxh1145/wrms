package com.cfrms.api.architecture;

import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.TreeSet;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructor;
import com.tngtech.archunit.core.domain.JavaEnumConstant;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaGenericArrayType;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaParameter;
import com.tngtech.archunit.core.domain.JavaParameterizedType;
import com.tngtech.archunit.core.domain.JavaType;
import com.tngtech.archunit.core.domain.JavaWildcardType;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition;

/**
 * Reusable ArchUnit rules enforcing WRMS/CFRMS backend modular monolith boundaries,
 * JPA ownership, DTO contracts, transaction propagation, and UTC time conventions
 * (R1, AD-2, AD-27, Consistency Conventions).
 */
public final class ArchitectureRules {

	private static final String PRODUCTION_BASE_PACKAGE = "com.cfrms.api";

	private static final String ENTITY_ANNOTATION = "jakarta.persistence.Entity";
	private static final String REPOSITORY_ANNOTATION = "org.springframework.stereotype.Repository";
	private static final String SPRING_DATA_REPOSITORY = "org.springframework.data.repository.Repository";

	private static final String REST_CONTROLLER_ANNOTATION = "org.springframework.web.bind.annotation.RestController";
	private static final String CONTROLLER_ANNOTATION = "org.springframework.stereotype.Controller";
	private static final String ERROR_CONTROLLER_INTERFACE = "org.springframework.boot.webmvc.error.ErrorController";
	private static final String REQUEST_BODY_ANNOTATION = "org.springframework.web.bind.annotation.RequestBody";

	private static final Set<String> MAPPING_ANNOTATIONS = Set.of(
		"org.springframework.web.bind.annotation.RequestMapping",
		"org.springframework.web.bind.annotation.GetMapping",
		"org.springframework.web.bind.annotation.PostMapping",
		"org.springframework.web.bind.annotation.PutMapping",
		"org.springframework.web.bind.annotation.PatchMapping",
		"org.springframework.web.bind.annotation.DeleteMapping"
	);

	private static final String SPRING_TRANSACTIONAL = "org.springframework.transaction.annotation.Transactional";
	private static final String JAKARTA_TRANSACTIONAL = "jakarta.transaction.Transactional";
	private static final String SCHEDULED_ANNOTATION = "org.springframework.scheduling.annotation.Scheduled";
	private static final String SCHEDULES_ANNOTATION = "org.springframework.scheduling.annotation.Schedules";

	private static final Set<String> FORBIDDEN_SPRING_ANNOTATIONS = Set.of(
		"org.springframework.scheduling.annotation.Async",
		"org.springframework.scheduling.annotation.EnableAsync",
		"org.springframework.context.event.EventListener",
		"org.springframework.transaction.event.TransactionalEventListener",
		"org.springframework.data.domain.DomainEvents",
		"org.springframework.data.domain.AfterDomainEventPublication"
	);

	private static final Set<String> FORBIDDEN_SPRING_TYPES = Set.of(
		"org.springframework.context.ApplicationEventPublisher",
		"org.springframework.context.ApplicationEvent",
		"org.springframework.context.ApplicationListener",
		"org.springframework.context.event.EventListener",
		"org.springframework.transaction.event.TransactionalEventListener",
		"org.springframework.scheduling.annotation.Async",
		"org.springframework.scheduling.annotation.EnableAsync",
		"org.springframework.data.domain.DomainEvents",
		"org.springframework.data.domain.AfterDomainEventPublication"
	);

	private static final Set<String> FORBIDDEN_JPA_ANNOTATIONS = Set.of(
		"org.hibernate.annotations.SoftDelete",
		"org.hibernate.annotations.SQLRestriction",
		"org.hibernate.annotations.Where",
		"org.hibernate.annotations.Filter",
		"org.hibernate.annotations.Filters",
		"org.hibernate.annotations.FilterDef",
		"org.hibernate.annotations.FilterDefs",
		"jakarta.persistence.Version"
	);

	private static final Set<String> JPA_RELATION_ANNOTATIONS = Set.of(
		"jakarta.persistence.OneToMany",
		"jakarta.persistence.OneToOne",
		"jakarta.persistence.ManyToOne",
		"jakarta.persistence.ManyToMany"
	);

	private static final Set<String> FORBIDDEN_DATE_TIME_TYPES = Set.of(
		"java.time.LocalDateTime",
		"java.util.Date",
		"java.sql.Date",
		"java.sql.Timestamp",
		"java.time.OffsetDateTime"
	);

	private static final List<String> AUDIENCE_PREFIXES = List.of("Resident", "Assignee", "Officer", "Admin");

	private static final Set<String> PAYLOAD_WRAPPER_TYPES = Set.of(
		"org.springframework.http.ResponseEntity",
		"java.util.Optional",
		"java.util.List",
		"java.util.Set",
		"java.util.Collection",
		"java.lang.Iterable"
	);

	private static final Set<String> NON_DTO_API_TYPES = Set.of(
		"void",
		"java.lang.Void",
		"java.lang.String",
		"java.lang.Object",
		"org.springframework.core.io.Resource",
		"org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody"
	);

	private final String basePackage;

	private ArchitectureRules(String basePackage) {
		this.basePackage = Objects.requireNonNull(basePackage, "basePackage");
	}

	public static ArchitectureRules forProduction() {
		return new ArchitectureRules(PRODUCTION_BASE_PACKAGE);
	}

	public static ArchitectureRules forBasePackage(String basePackage) {
		return new ArchitectureRules(basePackage);
	}

	public ArchRule featureModulesMustNotDependOnEachOther() {
		return SlicesRuleDefinition.slices()
			.matching(basePackage + ".modules.(*)..")
			.should().notDependOnEachOther()
			.allowEmptyShould(true)
			.as("Feature modules must not import or depend on other feature modules (R1)");
	}

	public ArchRule coreMustNotDependOnModulesIntegrationsOrJobs() {
		return ArchRuleDefinition.noClasses()
			.that().resideInAPackage(basePackage + ".core..")
			.should().dependOnClassesThat().resideInAnyPackage(
				basePackage + ".modules..",
				basePackage + ".integrations..",
				basePackage + ".jobs.."
			)
			.allowEmptyShould(true)
			.as("core packages must not depend on modules, integrations, or jobs (R1)");
	}

	public ArchRule integrationsMustNotDependOnModulesOrJobs() {
		return ArchRuleDefinition.noClasses()
			.that().resideInAPackage(basePackage + ".integrations..")
			.should().dependOnClassesThat().resideInAnyPackage(
				basePackage + ".modules..",
				basePackage + ".jobs.."
			)
			.allowEmptyShould(true)
			.as("integrations packages must not depend on modules or jobs (R1)");
	}

	public ArchRule modulesMustNotDependOnJobs() {
		return ArchRuleDefinition.noClasses()
			.that().resideInAPackage(basePackage + ".modules..")
			.should().dependOnClassesThat().resideInAPackage(basePackage + ".jobs..")
			.allowEmptyShould(true)
			.as("modules must not depend on jobs (R1)");
	}

	public ArchRule entitiesMustOnlyBeAccessedWithinOwnerPackage() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.and(annotatedWithName(ENTITY_ANNOTATION))
			.should(onlyBeAccessedWithinOwnerPackage("Entity"))
			.allowEmptyShould(true)
			.as("@Entity classes may only be used inside the owner package of their table (AD-27 rule 1)");
	}

	public ArchRule repositoriesMustOnlyBeAccessedWithinOwnerPackage() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.and(isRepositoryClass())
			.should(onlyBeAccessedWithinOwnerPackage("Repository"))
			.allowEmptyShould(true)
			.as("Repositories may only be used inside the owner package of their table (AD-27 rule 1)");
	}

	public ArchRule controllersMustNotReturnEntities() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.and(isControllerClass())
			.should(new ArchCondition<>("not return @Entity types directly or wrapped") {
				@Override
				public void check(JavaClass controller, ConditionEvents events) {
					for (JavaMethod method : httpHandlerMethodsOf(controller)) {
						Set<JavaClass> reachableTypes = collectReachableTypes(method.getReturnType(), true);
						for (JavaClass candidate : reachableTypes) {
							if (hasAnnotation(candidate, ENTITY_ANNOTATION)) {
								events.add(SimpleConditionEvent.violated(
									method,
									controller.getSimpleName() + "." + method.getName()
										+ "() exposes @Entity " + candidate.getName()
										+ " in return type " + method.getReturnType().getName()
								));
							}
						}
					}
				}
			})
			.allowEmptyShould(true)
			.as("Controllers must never return @Entity types (AD-27 rule 1; AD-2 rule 4)");
	}

	public ArchRule controllersMustOnlyReturnDtosOfOwnPrefix() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.and(isControllerClass())
			.and(notErrorController())
			.should(new ArchCondition<>("only return DTOs matching the controller's audience prefix") {
				@Override
				public void check(JavaClass controller, ConditionEvents events) {
					Set<String> namePrefixes = extractAudiencePrefixes(controller.getSimpleName());
					Set<String> pathPrefixes = extractAudiencePrefixesFromControllerPaths(controller);

					if (namePrefixes.size() > 1) {
						events.add(SimpleConditionEvent.violated(
							controller,
							"Controller " + controller.getName() + " mixes multiple audience prefixes: " + namePrefixes
						));
						return;
					}
					if (pathPrefixes.size() > 1) {
						events.add(SimpleConditionEvent.violated(
							controller,
							"Controller " + controller.getName() + " maps multiple audience URL prefixes: " + pathPrefixes
						));
						return;
					}
					if (!pathPrefixes.isEmpty() && !namePrefixes.equals(pathPrefixes)) {
						events.add(SimpleConditionEvent.violated(
							controller,
							"Controller " + controller.getName() + " path prefix " + pathPrefixes
								+ " does not match controller name prefix " + namePrefixes
						));
						return;
					}

					String controllerPrefix = namePrefixes.isEmpty() ? null : namePrefixes.iterator().next();

					for (JavaMethod method : httpHandlerMethodsOf(controller)) {
						Set<JavaClass> allReturnedClasses = collectReachableTypes(method.getReturnType(), true);
						for (JavaClass returned : allReturnedClasses) {
							if (!isInBasePackage(returned) || returned.isEnum() || isSharedFrameworkDto(returned)) {
								continue;
							}
							Set<String> dtoPrefixes = extractAudiencePrefixes(returned.getSimpleName());
							if (dtoPrefixes.size() > 1) {
								events.add(SimpleConditionEvent.violated(
									method,
									controller.getSimpleName() + "." + method.getName()
										+ "() returns DTO with ambiguous audience prefixes: " + returned.getName()
								));
								continue;
							}
							if (controllerPrefix == null) {
								if (!dtoPrefixes.isEmpty()) {
									events.add(SimpleConditionEvent.violated(
										method,
										"Shared controller " + controller.getSimpleName() + "." + method.getName()
											+ "() must not return audience DTO " + returned.getName()
									));
								}
							}
							else if (!dtoPrefixes.isEmpty() && !dtoPrefixes.contains(controllerPrefix)) {
								events.add(SimpleConditionEvent.violated(
									method,
									controller.getSimpleName() + "." + method.getName()
										+ "() (prefix " + controllerPrefix + ") returns DTO of another prefix: "
										+ returned.getName()
								));
							}
						}

						if (controllerPrefix != null) {
							for (JavaClass payload : unwrapPrimaryPayloadClasses(method.getReturnType())) {
								if (isNonPayloadReturnType(payload) || payload.isEnum() || isSharedFrameworkDto(payload)) {
									continue;
								}
								Set<String> payloadPrefixes = extractAudiencePrefixes(payload.getSimpleName());
								if (payloadPrefixes.isEmpty()) {
									events.add(SimpleConditionEvent.violated(
										method,
										controller.getSimpleName() + "." + method.getName()
											+ "() (prefix " + controllerPrefix + ") returns unprefixed DTO "
											+ payload.getName() + "; each audience prefix requires its own DTO"
									));
								}
							}
						}
					}
				}
			})
			.allowEmptyShould(true)
			.as("Controllers must only return DTOs of their own audience prefix (AD-2 rule 4)");
	}

	public ArchRule dtoSimpleNamesMustBeUnique() {
		return new ArchRule() {
			@Override
			public void check(JavaClasses classes) {
				Set<JavaClass> dtoClasses = collectDtoClasses(classes);
				Map<String, List<JavaClass>> bySimpleName = new HashMap<>();
				for (JavaClass dto : dtoClasses) {
					bySimpleName.computeIfAbsent(dto.getSimpleName(), ignored -> new ArrayList<>()).add(dto);
				}
				List<String> failures = new ArrayList<>();
				for (Map.Entry<String, List<JavaClass>> entry : bySimpleName.entrySet()) {
					if (entry.getValue().size() > 1) {
						List<String> fqns = entry.getValue().stream().map(JavaClass::getName).sorted().toList();
						failures.add("Duplicate DTO simple name '" + entry.getKey() + "': " + String.join(", ", fqns));
					}
				}
				if (!failures.isEmpty()) {
					throw new AssertionError("Architecture Violation [" + getDescription() + "]:\n"
						+ String.join("\n", failures));
				}
			}

			@Override
			public com.tngtech.archunit.lang.EvaluationResult evaluate(JavaClasses classes) {
				throw new UnsupportedOperationException("Use check(JavaClasses)");
			}

			@Override
			public ArchRule as(String newDescription) {
				return this;
			}

			@Override
			public ArchRule because(String reason) {
				return this;
			}

			@Override
			public ArchRule allowEmptyShould(boolean allowEmptyShould) {
				return this;
			}

			@Override
			public String getDescription() {
				return "DTO simple names must be unique across the backend (Conventions Git & CI)";
			}
		};
	}

	public ArchRule dtosMustBeTopLevelClasses() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.and(isDtoPredicate())
			.should(new ArchCondition<>("be declared as top-level classes (not nested)") {
				@Override
				public void check(JavaClass item, ConditionEvents events) {
					if (item.isNestedClass() || item.isInnerClass() || item.isMemberClass()) {
						events.add(SimpleConditionEvent.violated(
							item,
							"DTO " + item.getName() + " must be a top-level class/record, not nested inside another class"
						));
					}
				}
			})
			.allowEmptyShould(true)
			.as("DTOs must be top-level classes, never nested inside another class (Conventions)");
	}

	public ArchRule transactionalMustNotBePlacedOnControllersOrScheduledMethods() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.should(new ArchCondition<>("never combine @Transactional with controllers or @Scheduled") {
				@Override
				public void check(JavaClass clazz, ConditionEvents events) {
					boolean classHasTransactional = hasAnyTransactionalAnnotation(clazz);
					if (isControllerClass().test(clazz)) {
						if (classHasTransactional) {
							events.add(SimpleConditionEvent.violated(
								clazz,
								"Controller " + clazz.getName() + " must not be annotated with @Transactional"
							));
						}
						for (JavaMethod method : clazz.getMethods()) {
							if (hasAnyTransactionalAnnotation(method)) {
								events.add(SimpleConditionEvent.violated(
									method,
									"Controller method " + clazz.getSimpleName() + "." + method.getName()
										+ "() must not be annotated with @Transactional"
								));
							}
						}
					}

					for (JavaMethod method : clazz.getMethods()) {
						boolean isScheduled = hasAnnotation(method, SCHEDULED_ANNOTATION)
							|| hasAnnotation(method, SCHEDULES_ANNOTATION);
						if (isScheduled && (hasAnyTransactionalAnnotation(method) || classHasTransactional)) {
							events.add(SimpleConditionEvent.violated(
								method,
								"@Scheduled method " + clazz.getSimpleName() + "." + method.getName()
									+ "() must not be annotated with @Transactional (nor inside a @Transactional class)"
							));
						}
					}
				}
			})
			.allowEmptyShould(true)
			.as("@Transactional must never be placed on controllers or @Scheduled methods (AD-27 rule 4)");
	}

	public ArchRule transactionalPlacementMustFollowUseCaseAndCoreMandatoryRules() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.should(new ArchCondition<>("follow @Transactional placement rules (*UseCase or MANDATORY in core)") {
				@Override
				public void check(JavaClass clazz, ConditionEvents events) {
					checkForbiddenJakartaTransactional(clazz, events);
					checkSpringTransactionalAnnotation(clazz, clazz, events);
					for (JavaMethod method : clazz.getMethods()) {
						checkForbiddenJakartaTransactional(method, events);
						checkSpringTransactionalAnnotation(clazz, method, events);
					}
				}

				private void checkForbiddenJakartaTransactional(
					com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target,
					ConditionEvents events
				) {
					if (hasAnnotation(target, JAKARTA_TRANSACTIONAL)) {
						events.add(SimpleConditionEvent.violated(
							target,
							target + " uses jakarta.transaction.Transactional; use Spring @Transactional per AD-27 rule 4"
						));
					}
				}

				private void checkSpringTransactionalAnnotation(
					JavaClass ownerClass,
					com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target,
					ConditionEvents events
				) {
					Optional<JavaAnnotation<?>> opt = findAnnotation(target, SPRING_TRANSACTIONAL);
					if (opt.isEmpty()) {
						return;
					}
					String propagation = extractEnumPropertyName(opt.get(), "propagation").orElse("REQUIRED");
					if ("MANDATORY".equals(propagation)) {
						if (!ownerClass.getPackageName().startsWith(basePackage + ".core.")) {
							events.add(SimpleConditionEvent.violated(
								target,
								"@Transactional(MANDATORY) is only permitted on core write helpers, found on " + target
							));
						}
						return;
					}
					if (!ownerClass.getSimpleName().endsWith("UseCase")
						|| (!ownerClass.getPackageName().startsWith(basePackage + ".modules.")
							&& !ownerClass.getPackageName().equals(basePackage + ".jobs")
							&& !ownerClass.getPackageName().startsWith(basePackage + ".jobs."))) {
						events.add(SimpleConditionEvent.violated(
							target,
							"@Transactional(" + propagation + ") outside core MANDATORY is only permitted on *UseCase classes in modules/jobs, found on "
								+ target
						));
					}
				}
			})
			.allowEmptyShould(true)
			.as("Non-MANDATORY @Transactional is restricted to *UseCase classes; core write methods use MANDATORY (AD-27 rule 4)");
	}

	public ArchRule forbiddenTransactionalAttributesMustNotBeUsed() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.should(new ArchCondition<>("not use REQUIRES_NEW or noRollbackFor on @Transactional") {
				@Override
				public void check(JavaClass clazz, ConditionEvents events) {
					checkTarget(clazz, events);
					for (JavaMethod method : clazz.getMethods()) {
						checkTarget(method, events);
					}
				}

				private void checkTarget(
					com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target,
					ConditionEvents events
				) {
					Optional<JavaAnnotation<?>> opt = findAnnotation(target, SPRING_TRANSACTIONAL);
					if (opt.isEmpty()) {
						return;
					}
					JavaAnnotation<?> annotation = opt.get();
					String propagation = extractEnumPropertyName(annotation, "propagation").orElse("REQUIRED");
					if ("REQUIRES_NEW".equals(propagation)) {
						events.add(SimpleConditionEvent.violated(
							target,
							target + " uses forbidden Propagation.REQUIRES_NEW (AD-27 rule 4)"
						));
					}
					if (hasNonEmptyArrayProperty(annotation, "noRollbackFor")
						|| hasNonEmptyArrayProperty(annotation, "noRollbackForClassName")) {
						events.add(SimpleConditionEvent.violated(
							target,
							target + " uses forbidden noRollbackFor attribute on @Transactional (AD-27 rule 4)"
						));
					}
				}
			})
			.allowEmptyShould(true)
			.as("REQUIRES_NEW and noRollbackFor are forbidden (AD-27 rule 4)");
	}

	public ArchRule springEventsAndAsyncMustNotBeUsed() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.should(new ArchCondition<>("not use Spring application events or @Async") {
				@Override
				public void check(JavaClass clazz, ConditionEvents events) {
					for (String forbiddenAnnotation : FORBIDDEN_SPRING_ANNOTATIONS) {
						if (hasAnnotation(clazz, forbiddenAnnotation)) {
							events.add(SimpleConditionEvent.violated(
								clazz,
								clazz.getName() + " uses forbidden annotation @" + simpleNameOf(forbiddenAnnotation)
							));
						}
						for (JavaMethod method : clazz.getMethods()) {
							if (hasAnnotation(method, forbiddenAnnotation)) {
								events.add(SimpleConditionEvent.violated(
									method,
									method + " uses forbidden annotation @" + simpleNameOf(forbiddenAnnotation)
								));
							}
						}
					}
					for (Dependency dep : clazz.getDirectDependenciesFromSelf()) {
						if (FORBIDDEN_SPRING_TYPES.contains(dep.getTargetClass().getName())) {
							events.add(SimpleConditionEvent.violated(
								clazz,
								clazz.getName() + " depends on forbidden Spring event/async type "
									+ dep.getTargetClass().getName()
							));
						}
					}
				}
			})
			.allowEmptyShould(true)
			.as("Spring application events and @Async are forbidden (AD-27 rule 4)");
	}

	public ArchRule forbiddenJpaAnnotationsAndCascadeRemoveMustNotBeUsed() {
		return ArchRuleDefinition.classes()
			.that().resideInAPackage(basePackage + "..")
			.should(new ArchCondition<>("not use forbidden JPA/Hibernate annotations, cascade REMOVE/ALL, or orphanRemoval") {
				@Override
				public void check(JavaClass clazz, ConditionEvents events) {
					checkMember(clazz, events);
					for (JavaField field : clazz.getFields()) {
						checkMember(field, events);
					}
					for (JavaMethod method : clazz.getMethods()) {
						checkMember(method, events);
					}
				}

				private void checkMember(
					com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target,
					ConditionEvents events
				) {
					for (String forbidden : FORBIDDEN_JPA_ANNOTATIONS) {
						if (hasAnnotation(target, forbidden)) {
							events.add(SimpleConditionEvent.violated(
								target,
								target + " uses forbidden annotation " + forbidden + " (AD-27 rule 3)"
							));
						}
					}
					for (String relation : JPA_RELATION_ANNOTATIONS) {
						Optional<JavaAnnotation<?>> opt = findAnnotation(target, relation);
						if (opt.isEmpty()) {
							continue;
						}
						JavaAnnotation<?> annotation = opt.get();
						if (Boolean.TRUE.equals(annotation.get("orphanRemoval").orElse(Boolean.FALSE))) {
							events.add(SimpleConditionEvent.violated(
								target,
								target + " sets orphanRemoval = true on @" + simpleNameOf(relation) + " (AD-27 rule 3)"
							));
						}
						for (String cascadeConstant : extractEnumArrayPropertyNames(annotation, "cascade")) {
							if ("REMOVE".equals(cascadeConstant) || "ALL".equals(cascadeConstant)) {
								events.add(SimpleConditionEvent.violated(
									target,
									target + " uses forbidden cascade = CascadeType." + cascadeConstant
										+ " on @" + simpleNameOf(relation) + " (AD-27 rule 3)"
								));
							}
						}
					}
				}
			})
			.allowEmptyShould(true)
			.as("@SoftDelete, @SQLRestriction, @Where, @Filter, @Version, cascade=REMOVE/ALL, and orphanRemoval are forbidden (AD-27 rule 3)");
	}

	public ArchRule forbiddenDateTimeTypesMustNotBeUsedInEntitiesDtosAndAiContracts() {
		return new ArchRule() {
			@Override
			public void check(JavaClasses classes) {
				Set<JavaClass> targets = new LinkedHashSet<>();
				Set<JavaClass> dtoClasses = collectDtoClasses(classes);
				targets.addAll(dtoClasses);
				for (JavaClass clazz : classes) {
					if (!isInBasePackage(clazz)) {
						continue;
					}
					if (hasAnnotation(clazz, ENTITY_ANNOTATION)
						|| clazz.getPackageName().equals(basePackage + ".integrations.ai")
						|| clazz.getPackageName().startsWith(basePackage + ".integrations.ai.")) {
						targets.add(clazz);
					}
				}

				List<String> failures = new ArrayList<>();
				for (JavaClass target : targets) {
					for (JavaField field : target.getFields()) {
						checkTypeForForbiddenDateTime(
							target.getName() + "#" + field.getName(),
							field.getType(),
							failures
						);
					}
					for (JavaConstructor ctor : target.getConstructors()) {
						for (JavaParameter param : ctor.getParameters()) {
							checkTypeForForbiddenDateTime(
								target.getName() + ".<init>(param " + param.getIndex() + ")",
								param.getType(),
								failures
							);
						}
					}
					for (JavaMethod method : target.getMethods()) {
						checkTypeForForbiddenDateTime(
							target.getName() + "#" + method.getName() + "() return type",
							method.getReturnType(),
							failures
						);
						for (JavaParameter param : method.getParameters()) {
							checkTypeForForbiddenDateTime(
								target.getName() + "#" + method.getName() + "(param " + param.getIndex() + ")",
								param.getType(),
								failures
							);
						}
					}
				}

				if (!failures.isEmpty()) {
					throw new AssertionError("Architecture Violation [" + getDescription() + "]:\n"
						+ String.join("\n", failures));
				}
			}

			private void checkTypeForForbiddenDateTime(String location, JavaType rootType, List<String> failures) {
				for (JavaClass typeClass : collectReachableTypes(rootType, false)) {
					if (FORBIDDEN_DATE_TIME_TYPES.contains(typeClass.getName())) {
						failures.add(location + " uses forbidden date/time type " + typeClass.getName()
							+ " (use Instant or LocalDate per AD-27 rule 9)");
					}
				}
			}

			@Override
			public com.tngtech.archunit.lang.EvaluationResult evaluate(JavaClasses classes) {
				throw new UnsupportedOperationException("Use check(JavaClasses)");
			}

			@Override
			public ArchRule as(String newDescription) {
				return this;
			}

			@Override
			public ArchRule because(String reason) {
				return this;
			}

			@Override
			public ArchRule allowEmptyShould(boolean allowEmptyShould) {
				return this;
			}

			@Override
			public String getDescription() {
				return "Entities, DTOs, and AI contracts must use Instant/LocalDate, never LocalDateTime/Date/OffsetDateTime (AD-27 rule 9)";
			}
		};
	}

	private ArchCondition<JavaClass> onlyBeAccessedWithinOwnerPackage(String kind) {
		return new ArchCondition<>("only be placed in and accessed within its owner package") {
			@Override
			public void check(JavaClass targetClass, ConditionEvents events) {
				String ownerPkg = ownerPackageOf(targetClass);
				if (ownerPkg == null) {
					events.add(SimpleConditionEvent.violated(
						targetClass,
						kind + " " + targetClass.getName()
							+ " must reside inside core.<subpackage>, modules.<module>, or jobs"
					));
					return;
				}
				for (Dependency dep : targetClass.getDirectDependenciesToSelf()) {
					JavaClass origin = dep.getOriginClass();
					if (!isInBasePackage(origin)) {
						continue;
					}
					if (!isWithinPackage(origin.getPackageName(), ownerPkg)) {
						events.add(SimpleConditionEvent.violated(
							origin,
							kind + " " + targetClass.getName() + " (owned by " + ownerPkg
								+ ") must not be used by " + origin.getName()
						));
					}
				}
			}
		};
	}

	private String ownerPackageOf(JavaClass clazz) {
		String pkg = clazz.getPackageName();
		String corePrefix = basePackage + ".core.";
		if (pkg.startsWith(corePrefix)) {
			String remainder = pkg.substring(corePrefix.length());
			int dot = remainder.indexOf('.');
			String sub = dot >= 0 ? remainder.substring(0, dot) : remainder;
			return sub.isEmpty() ? null : corePrefix + sub;
		}
		String modulesPrefix = basePackage + ".modules.";
		if (pkg.startsWith(modulesPrefix)) {
			String remainder = pkg.substring(modulesPrefix.length());
			int dot = remainder.indexOf('.');
			String mod = dot >= 0 ? remainder.substring(0, dot) : remainder;
			return mod.isEmpty() ? null : modulesPrefix + mod;
		}
		String jobsPkg = basePackage + ".jobs";
		if (pkg.equals(jobsPkg) || pkg.startsWith(jobsPkg + ".")) {
			return jobsPkg;
		}
		return null;
	}

	private static boolean isWithinPackage(String packageName, String ownerPkg) {
		return packageName.equals(ownerPkg) || packageName.startsWith(ownerPkg + ".");
	}

	private boolean isInBasePackage(JavaClass clazz) {
		String pkg = clazz.getPackageName();
		return pkg.equals(basePackage) || pkg.startsWith(basePackage + ".");
	}

	private DescribedPredicate<JavaClass> isDtoPredicate() {
		return new DescribedPredicate<>("is a DTO") {
			@Override
			public boolean test(JavaClass input) {
				if (!isInBasePackage(input) || input.isEnum() || input.isAnnotation()
					|| input.isInterface() || input.isAnonymousClass()) {
					return false;
				}
				if (hasDtoSuffix(input.getSimpleName())) {
					return true;
				}
				// Also treat classes directly referenced as controller request/response types as DTOs.
				if (isSharedFrameworkDto(input) || hasAnnotation(input, ENTITY_ANNOTATION)) {
					return false;
				}
				for (Dependency dep : input.getDirectDependenciesToSelf()) {
					JavaClass origin = dep.getOriginClass();
					if (isInBasePackage(origin) && isControllerClass().test(origin) && notErrorController().test(origin)) {
						for (JavaMethod method : httpHandlerMethodsOf(origin)) {
							if (collectReachableTypes(method.getReturnType(), true).contains(input)) {
								return true;
							}
							for (JavaParameter param : method.getParameters()) {
								if (hasAnnotation(param, REQUEST_BODY_ANNOTATION)
									&& collectReachableTypes(param.getType(), true).contains(input)) {
									return true;
								}
							}
						}
					}
				}
				return false;
			}
		};
	}

	private Set<JavaClass> collectDtoClasses(JavaClasses classes) {
		Set<JavaClass> dtos = new LinkedHashSet<>();
		for (JavaClass clazz : classes) {
			if (!isInBasePackage(clazz) || clazz.isEnum() || clazz.isAnnotation()
				|| clazz.isInterface() || clazz.isAnonymousClass()) {
				continue;
			}
			if (hasDtoSuffix(clazz.getSimpleName())) {
				dtos.add(clazz);
			}
			if (isControllerClass().test(clazz) && notErrorController().test(clazz)) {
				for (JavaMethod method : httpHandlerMethodsOf(clazz)) {
					for (JavaClass ret : collectReachableTypes(method.getReturnType(), true)) {
						if (isCandidateApiDto(ret)) {
							dtos.add(ret);
						}
					}
					for (JavaParameter param : method.getParameters()) {
						if (hasAnnotation(param, REQUEST_BODY_ANNOTATION)) {
							for (JavaClass bodyType : collectReachableTypes(param.getType(), true)) {
								if (isCandidateApiDto(bodyType)) {
									dtos.add(bodyType);
								}
							}
						}
					}
				}
			}
		}
		return dtos;
	}

	private boolean isCandidateApiDto(JavaClass clazz) {
		return isInBasePackage(clazz)
			&& !clazz.isEnum()
			&& !clazz.isAnnotation()
			&& !clazz.isInterface()
			&& !clazz.isAnonymousClass()
			&& !isSharedFrameworkDto(clazz)
			&& !hasAnnotation(clazz, ENTITY_ANNOTATION);
	}

	private static boolean hasDtoSuffix(String simpleName) {
		return simpleName.endsWith("Dto") || simpleName.endsWith("Request") || simpleName.endsWith("Response");
	}

	private boolean isSharedFrameworkDto(JavaClass clazz) {
		String name = clazz.getName();
		return name.equals(basePackage + ".core.error.ApiError")
			|| name.equals(basePackage + ".core.error.ApiErrorField")
			|| clazz.getSimpleName().equals("PageResult");
	}

	private static boolean isNonPayloadReturnType(JavaClass clazz) {
		JavaClass effective = clazz.isArray() ? unwrapArrayComponent(clazz) : clazz;
		return effective.isPrimitive() || NON_DTO_API_TYPES.contains(effective.getName());
	}

	private List<JavaMethod> httpHandlerMethodsOf(JavaClass controller) {
		List<JavaMethod> result = new ArrayList<>();
		for (JavaMethod method : controller.getMethods()) {
			boolean hasMapping = MAPPING_ANNOTATIONS.stream().anyMatch(ann -> hasAnnotation(method, ann));
			boolean isPublicInstance = method.getModifiers().contains(com.tngtech.archunit.core.domain.JavaModifier.PUBLIC)
				&& !method.getModifiers().contains(com.tngtech.archunit.core.domain.JavaModifier.STATIC);
			if (hasMapping || isPublicInstance) {
				result.add(method);
			}
		}
		return result;
	}

	private Set<JavaClass> unwrapPrimaryPayloadClasses(JavaType returnType) {
		Set<JavaClass> payloads = new LinkedHashSet<>();
		Queue<JavaType> queue = new ArrayDeque<>();
		Set<JavaType> visited = new HashSet<>();
		queue.add(returnType);

		while (!queue.isEmpty()) {
			JavaType current = queue.poll();
			if (current == null || !visited.add(current)) {
				continue;
			}
			JavaClass raw = current.toErasure();
			if (isWrapperType(raw)) {
				if (current instanceof JavaParameterizedType parameterized) {
					queue.addAll(parameterized.getActualTypeArguments());
				}
				continue;
			}
			if (current instanceof JavaWildcardType wildcard) {
				queue.addAll(wildcard.getUpperBounds());
				continue;
			}
			if (current instanceof JavaGenericArrayType arrayType) {
				queue.add(arrayType.getComponentType());
				continue;
			}
			payloads.add(raw);
		}
		return payloads;
	}

	private boolean isWrapperType(JavaClass raw) {
		return PAYLOAD_WRAPPER_TYPES.contains(raw.getName()) || raw.getSimpleName().equals("PageResult");
	}

	private Set<JavaClass> collectReachableTypes(JavaType rootType, boolean traverseBasePackageFields) {
		Set<JavaClass> result = new LinkedHashSet<>();
		Queue<JavaType> queue = new ArrayDeque<>();
		Set<JavaType> visitedTypes = new HashSet<>();
		Set<JavaClass> traversedClasses = new HashSet<>();

		queue.add(rootType);
		while (!queue.isEmpty()) {
			JavaType current = queue.poll();
			if (current == null || !visitedTypes.add(current)) {
				continue;
			}
			if (current instanceof JavaParameterizedType parameterized) {
				JavaClass raw = parameterized.toErasure();
				result.add(raw);
				queue.addAll(parameterized.getActualTypeArguments());
				if (traverseBasePackageFields && isInBasePackage(raw) && traversedClasses.add(raw)) {
					enqueueFields(raw, queue);
				}
			}
			else if (current instanceof JavaWildcardType wildcard) {
				queue.addAll(wildcard.getUpperBounds());
				queue.addAll(wildcard.getLowerBounds());
			}
			else if (current instanceof JavaGenericArrayType arrayType) {
				queue.add(arrayType.getComponentType());
			}
			else {
				JavaClass raw = current.toErasure();
				if (raw.isArray()) {
					raw = unwrapArrayComponent(raw);
				}
				result.add(raw);
				if (traverseBasePackageFields && isInBasePackage(raw) && !raw.isEnum() && traversedClasses.add(raw)) {
					enqueueFields(raw, queue);
				}
			}
		}
		return result;
	}

	private static void enqueueFields(JavaClass raw, Queue<JavaType> queue) {
		for (JavaField field : raw.getFields()) {
			queue.add(field.getType());
		}
	}

	private static JavaClass unwrapArrayComponent(JavaClass arrayClass) {
		JavaClass current = arrayClass;
		while (current.isArray()) {
			current = current.getComponentType();
		}
		return current;
	}

	private static Set<String> extractAudiencePrefixes(String simpleName) {
		Set<String> found = new TreeSet<>();
		for (String word : splitCamelCaseWords(simpleName)) {
			if (AUDIENCE_PREFIXES.contains(word)) {
				found.add(word);
			}
		}
		return found;
	}

	private static List<String> splitCamelCaseWords(String text) {
		List<String> words = new ArrayList<>();
		if (text == null || text.isEmpty()) {
			return words;
		}
		StringBuilder current = new StringBuilder();
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (Character.isUpperCase(c) && !current.isEmpty()) {
				words.add(current.toString());
				current.setLength(0);
			}
			current.append(c);
		}
		if (!current.isEmpty()) {
			words.add(current.toString());
		}
		return words;
	}

	private static Set<String> extractAudiencePrefixesFromControllerPaths(JavaClass controller) {
		Set<String> prefixes = new TreeSet<>();
		List<String> classPaths = extractMappingPaths(controller);
		if (classPaths.isEmpty()) {
			classPaths = List.of("");
		}
		for (String classPath : classPaths) {
			collectPathPrefix(classPath, prefixes);
		}
		for (JavaMethod method : controller.getMethods()) {
			for (String methodPath : extractMappingPaths(method)) {
				for (String classPath : classPaths) {
					collectPathPrefix(joinPaths(classPath, methodPath), prefixes);
				}
			}
		}
		return prefixes;
	}

	private static void collectPathPrefix(String path, Set<String> out) {
		if (path == null) {
			return;
		}
		String normalized = path.startsWith("/") ? path : "/" + path;
		matchSegment(normalized, "/api/v1/resident", "Resident", out);
		matchSegment(normalized, "/api/v1/assignee", "Assignee", out);
		matchSegment(normalized, "/api/v1/officer", "Officer", out);
		matchSegment(normalized, "/api/v1/admin", "Admin", out);
	}

	private static void matchSegment(String path, String targetPrefix, String audienceToken, Set<String> out) {
		if (path.equals(targetPrefix) || path.startsWith(targetPrefix + "/")) {
			out.add(audienceToken);
		}
	}

	private static String joinPaths(String base, String sub) {
		String b = base == null ? "" : base;
		String s = sub == null ? "" : sub;
		if (b.endsWith("/") && s.startsWith("/")) {
			return b + s.substring(1);
		}
		if (!b.isEmpty() && !b.endsWith("/") && !s.isEmpty() && !s.startsWith("/")) {
			return b + "/" + s;
		}
		return b + s;
	}

	private static List<String> extractMappingPaths(
		com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target
	) {
		List<String> paths = new ArrayList<>();
		for (String mappingAnn : MAPPING_ANNOTATIONS) {
			Optional<JavaAnnotation<?>> opt = findAnnotation(target, mappingAnn);
			if (opt.isPresent()) {
				paths.addAll(extractStringArrayProperty(opt.get(), "value"));
				paths.addAll(extractStringArrayProperty(opt.get(), "path"));
			}
		}
		return paths;
	}

	private static List<String> extractStringArrayProperty(JavaAnnotation<?> annotation, String property) {
		Optional<Object> raw = annotation.get(property);
		if (raw.isEmpty()) {
			return List.of();
		}
		Object value = raw.get();
		if (value instanceof String str) {
			return str.isEmpty() ? List.of() : List.of(str);
		}
		if (value.getClass().isArray()) {
			int len = Array.getLength(value);
			List<String> out = new ArrayList<>(len);
			for (int i = 0; i < len; i++) {
				Object item = Array.get(value, i);
				if (item instanceof String str && !str.isEmpty()) {
					out.add(str);
				}
			}
			return out;
		}
		return List.of();
	}

	private static boolean hasNonEmptyArrayProperty(JavaAnnotation<?> annotation, String property) {
		Optional<Object> raw = annotation.get(property);
		if (raw.isEmpty()) {
			return false;
		}
		Object value = raw.get();
		return value.getClass().isArray() && Array.getLength(value) > 0;
	}

	private static Optional<String> extractEnumPropertyName(JavaAnnotation<?> annotation, String property) {
		Optional<Object> raw = annotation.get(property);
		if (raw.isEmpty()) {
			return Optional.empty();
		}
		Object value = raw.get();
		if (value instanceof JavaEnumConstant enumConstant) {
			return Optional.of(enumConstant.name());
		}
		if (value instanceof Enum<?> enumValue) {
			return Optional.of(enumValue.name());
		}
		return Optional.empty();
	}

	private static List<String> extractEnumArrayPropertyNames(JavaAnnotation<?> annotation, String property) {
		Optional<Object> raw = annotation.get(property);
		if (raw.isEmpty()) {
			return List.of();
		}
		Object value = raw.get();
		if (!value.getClass().isArray()) {
			return List.of();
		}
		int len = Array.getLength(value);
		List<String> out = new ArrayList<>(len);
		for (int i = 0; i < len; i++) {
			Object item = Array.get(value, i);
			if (item instanceof JavaEnumConstant enumConstant) {
				out.add(enumConstant.name());
			}
			else if (item instanceof Enum<?> enumValue) {
				out.add(enumValue.name());
			}
		}
		return out;
	}

	private static DescribedPredicate<JavaClass> annotatedWithName(String annotationName) {
		return new DescribedPredicate<>("annotated with @" + simpleNameOf(annotationName)) {
			@Override
			public boolean test(JavaClass input) {
				return hasAnnotation(input, annotationName);
			}
		};
	}

	private static DescribedPredicate<JavaClass> isRepositoryClass() {
		return new DescribedPredicate<>("is a repository") {
			@Override
			public boolean test(JavaClass input) {
				if (hasAnnotation(input, REPOSITORY_ANNOTATION) || input.getSimpleName().endsWith("Repository")) {
					return true;
				}
				return input.getAllRawInterfaces().stream()
					.anyMatch(iface -> iface.getName().equals(SPRING_DATA_REPOSITORY));
			}
		};
	}

	private static DescribedPredicate<JavaClass> isControllerClass() {
		return new DescribedPredicate<>("is a Spring MVC controller") {
			@Override
			public boolean test(JavaClass input) {
				return hasAnnotation(input, REST_CONTROLLER_ANNOTATION) || hasAnnotation(input, CONTROLLER_ANNOTATION);
			}
		};
	}

	private static DescribedPredicate<JavaClass> notErrorController() {
		return new DescribedPredicate<>("is not ErrorController") {
			@Override
			public boolean test(JavaClass input) {
				return input.getAllRawInterfaces().stream()
					.noneMatch(iface -> iface.getName().equals(ERROR_CONTROLLER_INTERFACE));
			}
		};
	}

	private static boolean hasAnyTransactionalAnnotation(
		com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target
	) {
		return hasAnnotation(target, SPRING_TRANSACTIONAL) || hasAnnotation(target, JAKARTA_TRANSACTIONAL);
	}

	private static boolean hasAnnotation(
		com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target,
		String annotationFqn
	) {
		return findAnnotation(target, annotationFqn).isPresent();
	}

	private static Optional<JavaAnnotation<?>> findAnnotation(
		com.tngtech.archunit.core.domain.properties.HasAnnotations<?> target,
		String annotationFqn
	) {
		for (JavaAnnotation<?> annotation : target.getAnnotations()) {
			if (annotation.getRawType().getName().equals(annotationFqn)) {
				return Optional.of(annotation);
			}
		}
		return Optional.empty();
	}

	private static String simpleNameOf(String fqn) {
		int idx = fqn.lastIndexOf('.');
		return idx >= 0 ? fqn.substring(idx + 1) : fqn;
	}
}
