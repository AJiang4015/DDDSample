package se.citerus.dddsample.domain.shared;

/**
 * 领域实体接口，如DDD书中所解释的。
 * 实体通过身份而非属性进行比较，具有唯一标识和生命周期。
 */
public interface DomainEntity<T> {

  /**
   * 实体通过身份而非属性进行比较。
   *
   * @param other 另一个实体
   * @return 如果身份相同则返回true，无论其他属性如何
   */
  boolean sameIdentityAs(T other);

}
