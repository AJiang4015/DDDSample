package se.citerus.dddsample.domain.model.voyage;

import se.citerus.dddsample.domain.shared.ValueObject;

import java.util.Objects;

/**
 * 航程编号。
 * 用于唯一标识一个特定的航程，这是一个值对象。
 */
public class VoyageNumber implements ValueObject<VoyageNumber> {

  private String number; // 航程编号字符串

  /**
   * 构造函数。
   *
   * @param number 航程编号
   */
  public VoyageNumber(String number) {
    Objects.requireNonNull(number);
    
    this.number = number;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null) return false;
    if (!(o instanceof VoyageNumber)) return false;

    final VoyageNumber other = (VoyageNumber) o;
    
    return sameValueAs(other);
  }

  @Override
  public int hashCode() {
    return number.hashCode();
  }

  @Override
  public boolean sameValueAs(VoyageNumber other) {
    return other != null && this.number.equals(other.number);
  }

  @Override
  public String toString() {
    return number;
  }

  /**
   * 获取航程编号字符串。
   * 
   * @return 航程编号字符串
   */
  public String idString() {
    return number;
  }

  VoyageNumber() {
    // Needed by Hibernate
  }
  
}
