package se.citerus.dddsample.domain.model.cargo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import se.citerus.dddsample.domain.model.location.Location;
import se.citerus.dddsample.domain.shared.AbstractSpecification;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.time.Instant;
import java.util.Objects;

/**
 * 路线规格。描述货物的起始地和目的地，以及到达截止时间。
 * 这是一个值对象，定义了客户对货物运输的需求。
 */
@Embeddable
public class RouteSpecification extends AbstractSpecification<Itinerary> implements ValueObject<RouteSpecification> {

  @ManyToOne()
  @JoinColumn(name = "spec_origin_id")
  private Location origin; // 起始地

  @ManyToOne()
  @JoinColumn(name = "spec_destination_id")
  private Location destination; // 目的地

  @Column(name = "spec_arrival_deadline", nullable = false)
  private Instant arrivalDeadline; // 到达截止时间

  /**
   * 构造函数。
   * 
   * @param origin          起始地 - 不能与目的地相同
   * @param destination     目的地 - 不能与起始地相同
   * @param arrivalDeadline 到达截止时间
   */
  public RouteSpecification(final Location origin, final Location destination, final Instant arrivalDeadline) {
    Objects.requireNonNull(origin, "Origin is required");
    Objects.requireNonNull(destination, "Destination is required");
    Objects.requireNonNull(arrivalDeadline, "Arrival deadline is required");
    Validate.isTrue(!origin.sameIdentityAs(destination), "Origin and destination can't be the same: " + origin);

    this.origin = origin;
    this.destination = destination;
    this.arrivalDeadline = arrivalDeadline;
  }

  /**
   * @return Specified origin location.
   */
  public Location origin() {
    return origin;
  }

  /**
   * @return Specfied destination location.
   */
  public Location destination() {
    return destination;
  }

  /**
   * @return Arrival deadline.
   */
  public Instant arrivalDeadline() {
    return arrivalDeadline;
  }

  @Override
  public boolean isSatisfiedBy(final Itinerary itinerary) {
    return itinerary != null &&
        origin().sameIdentityAs(itinerary.initialDepartureLocation()) &&
        destination().sameIdentityAs(itinerary.finalArrivalLocation()) &&
        arrivalDeadline().isAfter(itinerary.finalArrivalDate());
  }

  @Override
  public boolean sameValueAs(final RouteSpecification other) {
    return other != null && new EqualsBuilder().append(this.origin, other.origin)
        .append(this.destination, other.destination).append(this.arrivalDeadline, other.arrivalDeadline).isEquals();
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;

    final RouteSpecification that = (RouteSpecification) o;

    return sameValueAs(that);
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder().append(this.origin).append(this.destination).append(this.arrivalDeadline).toHashCode();
  }

  protected RouteSpecification() {
    // Needed by Hibernate
  }

}
