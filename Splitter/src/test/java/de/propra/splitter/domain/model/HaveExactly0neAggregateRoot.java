package de.propra.splitter.domain.model;

import static com.tngtech.archunit.lang.SimpleConditionEvent.satisfied;
import static com.tngtech.archunit.lang.SimpleConditionEvent.violated;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.library.dependencies.Slice;
import de.propra.splitter.annotations.AggregateRoot;
import java.util.List;
import java.util.stream.Collectors;

public class HaveExactly0neAggregateRoot extends ArchCondition<Slice> {

  public static final HaveExactly0neAggregateRoot HAVE_EXACTLY_ONE_AGGREGATE_ROOT = new HaveExactly0neAggregateRoot(
      "have exactly one Aggregate Root");

  HaveExactly0neAggregateRoot(String description, Object... args) {
    super(description, args);
  }

  public void check(Slice slice, ConditionEvents events) {
    List<String> rootNames = getAggregateRootNames(slice);
    String packageName = slice.iterator().next().getPackageName();
    int number0fAggregateRoots = rootNames.size();
    switch (number0fAggregateRoots) {
      case 0 -> events.add(violated(slice, packageName + " has no aggregate root"));
      case 1 -> events.add(satisfied(slice, "ok!"));
      default -> events.add(violated(slice, packageName + " has more than one aggregate root"));
    }
  }

  private List<String> getAggregateRootNames(Slice slice) {
    return slice.stream().filter(classInfo -> classInfo.isAnnotatedWith(AggregateRoot.class))
        .map(JavaClass::getName).collect(Collectors.toList());
  }
}