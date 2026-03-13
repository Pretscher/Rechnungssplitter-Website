package archTests;

import static de.propra.splitter.domain.model.HaveExactly0neAggregateRoot.HAVE_EXACTLY_ONE_AGGREGATE_ROOT;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;
import de.propra.splitter.SplitterApplication;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(packagesOf = SplitterApplication.class, importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchUnitTests {
  
  @ArchTest
  static final ArchRule onionTest = onionArchitecture()
      .domainModels("de.propra.splitter.domain.model..")
      .domainServices("de.propra.splitter.domain.service..")
      .applicationServices("de.propra.splitter.application.services..")
      .adapter("web", "de.propra.splitter.adapters.web.controller..")
      .adapter("database", "de.propra.splitter.adapters.repositories..")
      .allowEmptyShould(true);

  @ArchTest
  static final ArchRule implement_general_coding_practices = CompositeArchRule.of(
          GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS) //Don't use prints, use logs
      .and(GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING)
      .and(GeneralCodingRules.NO_CLASSES_SHOULD_USE_JODATIME)
      .and(GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION);

  @ArchTest
  static final ArchRule oneAggregateRootPerAggregate = slices().matching("..domain.model.(*)..")
      .should(HAVE_EXACTLY_ONE_AGGREGATE_ROOT);
}