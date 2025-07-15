package se.citerus.dddsample.domain.model.handling;

import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import se.citerus.dddsample.domain.model.cargo.Cargo;
import se.citerus.dddsample.domain.model.location.Location;
import se.citerus.dddsample.domain.model.voyage.Voyage;
import se.citerus.dddsample.domain.shared.DomainEvent;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.time.Instant;
import java.util.Objects;

/**
 * 处理事件用于注册事件，例如货物在某个时间在某个地点从承运人处卸载。
 * 
 * 处理事件从不同的事件记录应用程序发送，在事件发生后的某个时间，
 * 包含关于{@link se.citerus.dddsample.domain.model.cargo.TrackingId}、
 * {@link se.citerus.dddsample.domain.model.location.Location}、
 * 事件完成时间戳的信息，以及可能的{@link se.citerus.dddsample.domain.model.voyage.Voyage}信息。
 * 
 * 此类是HandlingEvent聚合的唯一成员，因此也是根。
 * 
 * 处理事件可能包含{@link Voyage}信息，如果是这样，
 * 事件类型必须是{@link Type#LOAD}或{@link Type#UNLOAD}。
 * 
 * 所有其他事件必须是{@link Type#RECEIVE}、{@link Type#CLAIM}或{@link Type#CUSTOMS}。
 */
@Entity(name = "HandlingEvent")
@Table(name = "HandlingEvent")
public final class HandlingEvent implements DomainEvent<HandlingEvent> {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private long id; // 数据库主键ID

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "voyage_id")
  private Voyage voyage; // 相关航程，可能为空

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "location_id")
  private Location location; // 事件发生地点

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cargo_id")
  private Cargo cargo; // 相关货物

  @Column
  private Instant completionTime; // 事件完成时间

  @Column
  private Instant registrationTime; // 事件注册时间

  @Column
  @Enumerated(value = EnumType.STRING)
  private HandlingEvent.Type type; // 处理事件类型

  /**
   * 处理事件类型。要么需要要么禁止承运人运输关联，永远不是可选的。
   */
  public enum Type implements ValueObject<Type> {
    LOAD(true), // 装载，需要航程信息
    UNLOAD(true), // 卸载，需要航程信息
    RECEIVE(false), // 接收，不需要航程信息
    CLAIM(false), // 认领，不需要航程信息
    CUSTOMS(false); // 海关，不需要航程信息

    private final boolean voyageRequired; // 是否需要航程信息

    /**
     * 私有枚举构造函数。
     *
     * @param voyageRequired 此事件类型是否关联航程
     */
    private Type(final boolean voyageRequired) {
      this.voyageRequired = voyageRequired;
    }

    /**
     * 检查此事件类型是否需要航程关联。
     * 
     * @return 如果此事件类型需要航程关联则返回true
     */
    public boolean requiresVoyage() {
      return voyageRequired;
    }

    /**
     * 检查此事件类型是否禁止航程关联。
     * 
     * @return 如果此事件类型禁止航程关联则返回true
     */
    public boolean prohibitsVoyage() {
      return !requiresVoyage();
    }

    @Override
    public boolean sameValueAs(Type other) {
      return this.equals(other);
    }

  }

  /**
   * @param cargo            cargo
   * @param completionTime   completion time, the reported time that the event
   *                         actually happened (e.g. the receive took place).
   * @param registrationTime registration time, the time the message is received
   * @param type             type of event
   * @param location         where the event took place
   * @param voyage           the voyage
   */
  public HandlingEvent(final Cargo cargo,
      final Instant completionTime,
      final Instant registrationTime,
      final Type type,
      final Location location,
      final Voyage voyage) {
    Objects.requireNonNull(cargo, "Cargo is required");
    Objects.requireNonNull(completionTime, "Completion time is required");
    Objects.requireNonNull(registrationTime, "Registration time is required");
    Objects.requireNonNull(type, "Handling event type is required");
    Objects.requireNonNull(location, "Location is required");
    Objects.requireNonNull(voyage, "Voyage is required");

    if (type.prohibitsVoyage()) {
      throw new IllegalArgumentException("Voyage is not allowed with event type " + type);
    }

    this.voyage = voyage;
    this.completionTime = completionTime;
    this.registrationTime = registrationTime;
    this.type = type;
    this.location = location;
    this.cargo = cargo;
  }

  /**
   * @param cargo            cargo
   * @param completionTime   completion time, the reported time that the event
   *                         actually happened (e.g. the receive took place).
   * @param registrationTime registration time, the time the message is received
   * @param type             type of event
   * @param location         where the event took place
   */
  public HandlingEvent(final Cargo cargo,
      final Instant completionTime,
      final Instant registrationTime,
      final Type type,
      final Location location) {
    Objects.requireNonNull(cargo, "Cargo is required");
    Objects.requireNonNull(completionTime, "Completion time is required");
    Objects.requireNonNull(registrationTime, "Registration time is required");
    Objects.requireNonNull(type, "Handling event type is required");
    Objects.requireNonNull(location, "Location is required");

    if (type.requiresVoyage()) {
      throw new IllegalArgumentException("Voyage is required for event type " + type);
    }

    this.completionTime = completionTime;
    this.registrationTime = registrationTime;
    this.type = type;
    this.location = location;
    this.cargo = cargo;
    this.voyage = null;
  }

  public Type type() {
    return this.type;
  }

  public Voyage voyage() {
    return Objects.requireNonNullElse(this.voyage, Voyage.NONE);
  }

  public Instant completionTime() {
    return this.completionTime;
  }

  public Instant registrationTime() {
    return this.registrationTime;
  }

  public Location location() {
    return this.location;
  }

  public Cargo cargo() {
    return this.cargo;
  }

  public long id() {
    return this.id;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;

    final HandlingEvent event = (HandlingEvent) o;

    return sameEventAs(event);
  }

  @Override
  public boolean sameEventAs(final HandlingEvent other) {
    return other != null && new EqualsBuilder().append(this.cargo, other.cargo).append(this.voyage, other.voyage)
        .append(this.completionTime, other.completionTime).append(this.location, other.location)
        .append(this.type, other.type).isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder().append(cargo).append(voyage).append(completionTime).append(location).append(type)
        .toHashCode();
  }

  @Override
  public String toString() {
    final StringBuilder builder = new StringBuilder("\n--- Handling event ---\n").append("Cargo: ")
        .append(cargo.trackingId()).append("\n").append("Type: ").append(type).append("\n").append("Location: ")
        .append(location.name()).append("\n").append("Completed on: ").append(completionTime).append("\n")
        .append("Registered on: ").append(registrationTime).append("\n");

    if (voyage != null) {
      builder.append("Voyage: ").append(voyage.voyageNumber()).append("\n");
    }

    return builder.toString();
  }

  protected HandlingEvent() {
    // Needed by Hibernate
  }
}
