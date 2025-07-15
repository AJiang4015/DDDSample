package se.citerus.dddsample.domain.model.voyage;

import jakarta.persistence.*;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import se.citerus.dddsample.domain.model.location.Location;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.time.Instant;

/**
 * 承运人运输。表示船只从一个位置到另一个位置的航行。
 * 这是一个值对象，包含出发地、到达地以及相应的时间信息。
 */
@Entity(name = "CarrierMovement")
@Table(name = "CarrierMovement")
public final class CarrierMovement implements ValueObject<CarrierMovement> {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private long id; // 数据库主键ID

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "arrival_location_id", nullable = false)
  private Location arrivalLocation; // 到达地

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "departure_location_id", nullable = false)
  private Location departureLocation; // 出发地

  @Column(name = "arrival_time", nullable = false)
  private Instant arrivalTime; // 到达时间

  @Column(name = "departure_time", nullable = false)
  private Instant departureTime; // 出发时间

  // 空对象模式
  public static final CarrierMovement NONE = new CarrierMovement(
      Location.UNKNOWN, Location.UNKNOWN,
      Instant.ofEpochMilli(0), Instant.ofEpochMilli(0));

  /**
   * 构造函数。
   *
   * @param departureLocation 出发地
   * @param arrivalLocation   到达地
   * @param departureTime     出发时间
   * @param arrivalTime       到达时间
   */
  // TODO make package local
  public CarrierMovement(Location departureLocation,
      Location arrivalLocation,
      Instant departureTime,
      Instant arrivalTime) {
    // noinspection ObviousNullCheck
    Validate.noNullElements(new Object[] { departureLocation, arrivalLocation, departureTime, arrivalTime });
    this.departureTime = departureTime;
    this.arrivalTime = arrivalTime;
    this.departureLocation = departureLocation;
    this.arrivalLocation = arrivalLocation;
  }

  /**
   * 获取出发地。
   * 
   * @return 出发地
   */
  public Location departureLocation() {
    return departureLocation;
  }

  /**
   * 获取到达地。
   * 
   * @return 到达地
   */
  public Location arrivalLocation() {
    return arrivalLocation;
  }

  /**
   * 获取出发时间。
   * 
   * @return 出发时间
   */
  public Instant departureTime() {
    return departureTime;
  }

  /**
   * @return Time of arrival.
   */
  public Instant arrivalTime() {
    return arrivalTime;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;

    final CarrierMovement that = (CarrierMovement) o;

    return sameValueAs(that);
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder().append(this.departureLocation).append(this.departureTime).append(this.arrivalLocation)
        .append(this.arrivalTime).toHashCode();
  }

  @Override
  public boolean sameValueAs(CarrierMovement other) {
    return other != null && new EqualsBuilder().append(this.departureLocation, other.departureLocation)
        .append(this.departureTime, other.departureTime).append(this.arrivalLocation, other.arrivalLocation)
        .append(this.arrivalTime, other.arrivalTime).isEquals();
  }

  CarrierMovement() {
    // Needed by Hibernate
  }

}
