package se.citerus.dddsample.domain.shared;

import java.io.Serializable;

/**
 * 值对象接口，如DDD书中所描述的。
 * 值对象通过属性值进行比较，没有独立的身份标识。
 */
public interface ValueObject<T> extends Serializable {

  /**
   * 值对象通过其属性值进行比较，它们没有身份标识。
   *
   * @param other 另一个值对象
   * @return 如果给定值对象和此值对象的属性相同，则返回<code>true</code>
   */
  boolean sameValueAs(T other);

}
