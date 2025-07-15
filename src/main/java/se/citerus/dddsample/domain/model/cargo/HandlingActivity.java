package se.citerus.dddsample.domain.model.cargo;

import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import se.citerus.dddsample.domain.model.handling.HandlingEvent;
import se.citerus.dddsample.domain.model.location.Location;
import se.citerus.dddsample.domain.model.voyage.Voyage;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.util.Objects;

/**
 * 处理活动。
 * 表示货物如何以及在何处被处理，可用于表达对货物未来预期发生情况的预测。
 * 这是一个值对象，包含处理事件类型、位置和可选的航程信息。
 */
@Embeddable
public class HandlingActivity implements ValueObject<HandlingActivity> {

  // TODO 是否也让HandlingActivity成为HandlingEvent的一部分？存在一些重叠。

  @Enumerated(value = EnumType.STRING)
  @Column(name = "next_expected_handling_event_type")
  public HandlingEvent.Type type; // 处理事件类型

  @ManyToOne()
  @JoinColumn(name = "next_expected_location_id")
  public Location location; // 处理位置

  @ManyToOne
  @JoinColumn(name = "next_expected_voyage_id")
  public Voyage voyage; // 相关航程（可选）

  /**
   * 构造函数（不包含航程）。
   * 
   * @param type     处理事件类型
   * @param location 处理位置
   */
  public HandlingActivity(final HandlingEvent.Type type, final Location location) {
    Objects.requireNonNull(type, "Handling event type is required");
    Objects.requireNonNull(location, "Location is required");

    this.type = type;
    this.location = location;
  }

  /**
   * 构造函数（包含航程）。
   * 
   * @param type     处理事件类型
   * @param location 处理位置
   * @param voyage   相关航程
   */
  public HandlingActivity(final HandlingEvent.Type type, final Location location, final Voyage voyage) {
    Objects.requireNonNull(type, "Handling event type is required");
    Objects.requireNonNull(location, "Location is required");
    Objects.requireNonNull(voyage, "Voyage is required");

    this.type = type;
    this.location = location;
    this.voyage = voyage;
  }

  /**
   * 获取处理事件类型。
   * 
   * @return 处理事件类型
   */
  public HandlingEvent.Type type() {
    return type;
  }

  /**
   * 获取处理位置。
   * 
   * @return 处理位置
   */
  public Location location() {
    return location;
  }

  /**
   * 获取相关航程。
   * 
   * @return 相关航程，可能为null
   */
  public Voyage voyage() {
    return voyage;
  }

  @Override
  public boolean sameValueAs(final HandlingActivity other) {
    return other != null && new EqualsBuilder().append(this.type, other.type).append(this.location, other.location)
        .append(this.voyage, other.voyage).isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder().append(this.type).append(this.location).append(this.voyage).toHashCode();
  }

  @Override
  public boolean equals(final Object obj) {
    if (obj == this)
      return true;
    if (obj == null)
      return false;
    if (obj.getClass() != this.getClass())
      return false;

    HandlingActivity other = (HandlingActivity) obj;

    return sameValueAs(other);
  }

  protected HandlingActivity() {
    // Needed by Hibernate
  }

}
