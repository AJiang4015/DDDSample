package se.citerus.dddsample.domain.model.cargo;

import se.citerus.dddsample.domain.shared.ValueObject;

/**
 * 运输状态。
 * 表示货物的不同运输状态。
 */
public enum TransportStatus implements ValueObject<TransportStatus> {
  NOT_RECEIVED, // 未接收
  IN_PORT, // 在港口
  ONBOARD_CARRIER, // 在承运人船上
  CLAIMED, // 已认领
  UNKNOWN; // 未知状态

  @Override
  public boolean sameValueAs(final TransportStatus other) {
    return this.equals(other);
  }
}
