package se.citerus.dddsample.domain.model.cargo;

import se.citerus.dddsample.domain.shared.ValueObject;

/**
 * 路由状态。
 * 表示货物的路由规划状态。
 */
public enum RoutingStatus implements ValueObject<RoutingStatus> {
  NOT_ROUTED, // 未路由
  ROUTED, // 已路由
  MISROUTED; // 路由错误

  @Override
  public boolean sameValueAs(final RoutingStatus other) {
    return this.equals(other);
  }

}
