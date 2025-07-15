package se.citerus.dddsample.application;

import se.citerus.dddsample.domain.model.cargo.TrackingId;
import se.citerus.dddsample.domain.model.handling.CannotCreateHandlingEventException;
import se.citerus.dddsample.domain.model.handling.HandlingEvent;
import se.citerus.dddsample.domain.model.location.UnLocode;
import se.citerus.dddsample.domain.model.voyage.VoyageNumber;

import java.time.Instant;

/**
 * 处理事件服务。
 * 这是一个应用服务接口，负责在系统中注册处理事件，
 * 并通知相关方货物已被处理。
 */
public interface HandlingEventService {

  /**
   * 在系统中注册处理事件，并通知相关方货物已被处理。
   *
   * @param completionTime 事件完成时间
   * @param trackingId     货物跟踪ID
   * @param voyageNumber   航程编号
   * @param unLocode       事件发生地点的UN位置代码
   * @param type           事件类型
   * @throws CannotCreateHandlingEventException 如果处理事件代表未知位置或货物
   */
  void registerHandlingEvent(Instant completionTime,
      TrackingId trackingId,
      VoyageNumber voyageNumber,
      UnLocode unLocode,
      HandlingEvent.Type type) throws CannotCreateHandlingEventException;

}
