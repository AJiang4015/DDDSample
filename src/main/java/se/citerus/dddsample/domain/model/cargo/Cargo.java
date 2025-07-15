package se.citerus.dddsample.domain.model.cargo;

import jakarta.persistence.*;
import se.citerus.dddsample.domain.model.handling.HandlingHistory;
import se.citerus.dddsample.domain.model.location.Location;
import se.citerus.dddsample.domain.shared.DomainEntity;

import java.util.List;
import java.util.Objects;

/**
 * 货物实体类。这是领域模型中的核心类，
 * 是 Cargo-Itinerary-Leg-Delivery-RouteSpecification 聚合的根。
 *
 * 货物通过唯一的跟踪ID进行标识，并且总是有一个起始地和路线规格。
 * 货物的生命周期从预订程序开始，此时分配跟踪ID。在预订和初始路由之间的
 * （短暂）时间内，货物没有行程安排。
 *
 * 预订员请求与路线规格匹配的可能路线列表，并将货物分配给一条路线。
 * 分配给货物的路线由行程安排描述。
 *
 * 货物可以在运输过程中根据客户需求重新路由，在这种情况下，
 * 为货物指定新路线并请求新路线。旧的行程安排作为值对象被丢弃，
 * 新的行程安排被附加。
 *
 * 也可能发生货物意外误送的情况，这应该通知相关人员并触发重新路由程序。
 *
 * 当货物被处理时，交付状态会发生变化。关于货物交付的所有信息都包含在
 * Delivery值对象中，每当货物被处理事件注册触发的异步事件处理时，
 * 该值对象就会被替换。
 *
 * 交付也可能受到路由变化的影响，即当路线规格发生变化或货物被分配到
 * 新路线时。在这种情况下，交付更新在货物聚合内同步执行。
 *
 * 货物的生命周期在客户认领货物时结束。
 *
 * 货物聚合和整个领域模型是为了解决货物预订和跟踪问题而构建的。
 * 用于确定货物是否误送、货物当前状态（在承运人船上、在港口等）的
 * 所有重要业务规则都在此聚合中捕获。
 *
 */
@Entity(name = "Cargo")
@Table(name = "Cargo")
public class Cargo implements DomainEntity<Cargo> {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private long id; // 数据库主键ID

  @Column(name = "tracking_id", unique = true)
  private String trackingId; // 货物跟踪ID，业务唯一标识

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "origin_id")
  private Location origin; // 货物起始地

  @Embedded
  private RouteSpecification routeSpecification; // 路线规格，包含起始地和目的地

  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name = "cargo_id")
  private List<Leg> itinerary; // 行程安排，包含多个航段 // TODO 考虑是否可以映射为Itinerary对象

  @Embedded
  private Delivery delivery; // 交付信息，包含货物当前状态

  /**
   * 创建新货物的构造函数
   * 
   * @param trackingId         跟踪ID
   * @param routeSpecification 路线规格
   */
  public Cargo(final TrackingId trackingId, final RouteSpecification routeSpecification) {
    Objects.requireNonNull(trackingId, "Tracking ID is required");
    Objects.requireNonNull(routeSpecification, "Route specification is required");

    this.trackingId = trackingId.idString();
    // 货物起始地永远不会改变，即使路线规格发生变化。
    // 但是，在创建时，货物起始地可以从初始路线规格中派生。
    this.origin = routeSpecification.origin();
    this.routeSpecification = routeSpecification;

    this.delivery = Delivery.derivedFrom(
        this.routeSpecification, null, HandlingHistory.EMPTY);
  }

  /**
   * 创建带有行程安排的货物的构造函数
   * 
   * @param trackingId         跟踪ID
   * @param routeSpecification 路线规格
   * @param itinerary          行程安排
   */
  public Cargo(TrackingId trackingId, RouteSpecification routeSpecification, Itinerary itinerary) {
    Objects.requireNonNull(trackingId, "Tracking ID is required");
    Objects.requireNonNull(routeSpecification, "Route specification is required");
    this.trackingId = trackingId.idString();
    this.origin = routeSpecification.origin();
    this.routeSpecification = routeSpecification;
    this.itinerary = itinerary.legs();

    // 根据路线规格、行程安排和空的处理历史派生交付信息
    this.delivery = Delivery.derivedFrom(
        this.routeSpecification, new Itinerary(this.itinerary), HandlingHistory.EMPTY);
  }

  /**
   * 跟踪ID是此实体的标识，并且是唯一的。
   *
   * @return 跟踪ID
   */
  public TrackingId trackingId() {
    return new TrackingId(trackingId);
  }

  /**
   * @return 起始地位置
   */
  public Location origin() {
    return origin;
  }

  /**
   * @return 交付信息，永远不为null
   */
  public Delivery delivery() {
    return delivery;
  }

  /**
   * @return 货物的数据库ID，注意这个ID不是跟踪ID
   */
  public long id() {
    return id;
  }

  /**
   * @return 行程安排，永远不为null
   */
  public Itinerary itinerary() {
    if (itinerary == null || itinerary.isEmpty()) {
      return Itinerary.EMPTY_ITINERARY;
    }
    return new Itinerary(itinerary);
  }

  /**
   * @return 路线规格
   */
  public RouteSpecification routeSpecification() {
    return routeSpecification;
  }

  /**
   * 为此货物指定新路线。
   *
   * @param routeSpecification 路线规格
   */
  public void specifyNewRoute(final RouteSpecification routeSpecification) {
    Objects.requireNonNull(routeSpecification, "Route specification is required");

    this.routeSpecification = routeSpecification;
    Itinerary itineraryForRouting = this.itinerary != null && !this.itinerary.isEmpty() ? new Itinerary(this.itinerary)
        : null;
    // 在货物聚合内同步处理一致性
    this.delivery = delivery.updateOnRouting(this.routeSpecification, itineraryForRouting);
  }

  /**
   * 为此货物附加新的行程安排。
   *
   * @param itinerary 行程安排，不能为null
   */
  public void assignToRoute(final Itinerary itinerary) {
    Objects.requireNonNull(itinerary, "Itinerary is required for assignment");

    this.itinerary = itinerary.legs();
    // 在货物聚合内同步处理一致性
    this.delivery = delivery.updateOnRouting(this.routeSpecification, itinerary);
  }

  /**
   * 根据当前路线规格、行程安排和货物处理情况更新货物聚合状态的所有方面。
   *
   * 当这三者中的任何一个发生变化时，即当为货物指定新路线、
   * 将货物分配给路线或处理货物时，必须重新计算状态。
   *
   * {@link RouteSpecification} 和 {@link Itinerary} 都在货物聚合内，
   * 因此对它们的更改会导致状态<b>同步</b>更新，
   * 但对交付历史的更改（当货物被处理时）会导致状态更新
   * <b>异步</b>发生，因为
   * {@link se.citerus.dddsample.domain.model.handling.HandlingEvent} 在
   * 不同的聚合中。
   *
   * @param handlingHistory 处理历史
   */
  public void deriveDeliveryProgress(final HandlingHistory handlingHistory) {
    // Delivery是一个值对象，所以我们可以简单地丢弃旧的
    // 并用新的替换它
    this.delivery = Delivery.derivedFrom(routeSpecification(), itinerary(),
        handlingHistory.filterOnCargo(new TrackingId(this.trackingId)));
  }

  @Override
  public boolean sameIdentityAs(final Cargo other) {
    return other != null && trackingId.equals(other.trackingId);
  }

  /**
   * @param object 要比较的对象
   * @return 如果它们具有相同的标识则返回true
   * @see #sameIdentityAs(Cargo)
   */
  @Override
  public boolean equals(final Object object) {
    if (this == object)
      return true;
    if (object == null || getClass() != object.getClass())
      return false;

    final Cargo other = (Cargo) object;
    return sameIdentityAs(other);
  }

  /**
   * @return 跟踪ID的哈希码
   */
  @Override
  public int hashCode() {
    return trackingId.hashCode();
  }

  @Override
  public String toString() {
    return trackingId;
  }

  protected Cargo() {
    // Needed by Hibernate
  }

}
