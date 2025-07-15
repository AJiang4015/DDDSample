package se.citerus.dddsample.domain.model.cargo;

import org.apache.commons.lang3.Validate;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.util.Objects;

/**
 * 唯一标识特定货物的跟踪ID。由应用程序自动生成。
 * 这是一个值对象，用于在整个系统中标识和跟踪货物。
 */
public final class TrackingId implements ValueObject<TrackingId> {

  private String id; // 跟踪ID字符串

  /**
   * 构造函数。
   *
   * @param id ID字符串
   */
  public TrackingId(final String id) {
    Objects.requireNonNull(id);
    Validate.notEmpty(id);
    this.id = id;
  }

  /**
   * @return 此跟踪ID的字符串表示
   */
  public String idString() {
    return id;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;

    TrackingId other = (TrackingId) o;

    return sameValueAs(other);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public boolean sameValueAs(TrackingId other) {
    return other != null && this.id.equals(other.id);
  }

  @Override
  public String toString() {
    return id;
  }

  TrackingId() {
    // Hibernate需要的无参构造函数
  }
}
