package se.citerus.dddsample.domain.model.location;

import jakarta.persistence.*;
import se.citerus.dddsample.domain.shared.DomainEntity;

import java.util.Objects;

/**
 * 位置是我们模型中旅程的停靠点，例如货物的起始地或目的地，
 * 或承运人运输的端点。它由UN位置代码唯一标识。
 */
@Entity(name = "Location")
@Table(name = "Location")
public final class Location implements DomainEntity<Location> {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private long id; // 数据库主键ID

  @Column(nullable = false, unique = true, updatable = false)
  private String unlocode; // UN位置代码

  @Column(nullable = false)
  private String name; // 位置名称

  /**
   * 标记未知位置的特殊位置对象。
   */
  public static final Location UNKNOWN = new Location(
      new UnLocode("XXXXX"), "Unknown location");

  /**
   * 包级别构造函数，用于测试和示例数据。
   *
   * @param unLocode UN位置代码
   * @param name     位置名称
   * @throws IllegalArgumentException 如果UN位置代码或名称为null
   */
  public Location(final UnLocode unLocode, final String name) {
    Objects.requireNonNull(unLocode);
    Objects.requireNonNull(name);

    this.unlocode = unLocode.idString();
    this.name = name;
  }

  // Used by JPA
  public Location(String unloCode, String name) {
    this.unlocode = unloCode;
    this.name = name;
  }

  /**
   * @return UN Locode for this location.
   */
  public UnLocode unLocode() {
    return new UnLocode(unlocode);
  }

  /**
   * @return Actual name of this location, e.g. "Stockholm".
   */
  public String name() {
    return name;
  }

  public String code() {
    return unlocode;
  }

  public long id() {
    return id;
  }

  /**
   * @param object to compare
   * @return Since this is an entiy this will be true iff UN locodes are equal.
   */
  @Override
  public boolean equals(final Object object) {
    if (object == null) {
      return false;
    }
    if (this == object) {
      return true;
    }
    if (!(object instanceof Location other)) {
      return false;
    }
    return sameIdentityAs(other);
  }

  @Override
  public boolean sameIdentityAs(final Location other) {
    return this.unlocode.equals(other.unlocode);
  }

  /**
   * @return Hash code of UN locode.
   */
  @Override
  public int hashCode() {
    return unlocode.hashCode();
  }

  @Override
  public String toString() {
    return name + " [" + unlocode + "]";
  }

  Location() {
    // Needed by Hibernate
  }

}
