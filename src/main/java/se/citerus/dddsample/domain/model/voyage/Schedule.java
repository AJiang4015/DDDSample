package se.citerus.dddsample.domain.model.voyage;

import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 航程时间表。
 * 这是一个值对象，包含航程中所有承运人运输的列表。
 */
public class Schedule implements ValueObject<Schedule> {

  private List<CarrierMovement> carrierMovements = Collections.emptyList(); // 承运人运输列表

  public static final Schedule EMPTY = new Schedule(); // 空时间表

  /**
   * 构造函数。
   * 
   * @param carrierMovements 承运人运输列表
   */
  public Schedule(final List<CarrierMovement> carrierMovements) {
    Objects.requireNonNull(carrierMovements);
    Validate.noNullElements(carrierMovements);
    Validate.notEmpty(carrierMovements);

    this.carrierMovements = carrierMovements;
  }

  /**
   * 获取承运人运输列表。
   * 
   * @return 承运人运输的不可变列表
   */
  public List<CarrierMovement> carrierMovements() {
    return Collections.unmodifiableList(carrierMovements);
  }

  @Override
  public boolean sameValueAs(final Schedule other) {
    return other != null && this.carrierMovements.equals(other.carrierMovements);
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    final Schedule that = (Schedule) o;

    return sameValueAs(that);
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder().append(this.carrierMovements).toHashCode();
  }

  Schedule() {
    // Needed by Hibernate
  }

}
