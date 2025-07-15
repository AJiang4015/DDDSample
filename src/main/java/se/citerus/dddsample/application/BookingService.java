package se.citerus.dddsample.application;

import se.citerus.dddsample.domain.model.cargo.Itinerary;
import se.citerus.dddsample.domain.model.cargo.TrackingId;
import se.citerus.dddsample.domain.model.location.UnLocode;

import java.time.Instant;
import java.util.List;

/**
 * 货物预订服务接口。
 * 定义了货物预订、路线规划和路线分配的核心业务操作。
 */
public interface BookingService {

  /**
   * 在跟踪系统中注册新货物，尚未路由。
   *
   * @param origin          货物起始地
   * @param destination     货物目的地
   * @param arrivalDeadline 到达截止时间
   * @return 货物跟踪ID
   */
  TrackingId bookNewCargo(UnLocode origin, UnLocode destination, Instant arrivalDeadline);

  /**
   * 请求描述此货物可能路线的行程安排列表。
   *
   * @param trackingId 货物跟踪ID
   * @return 此货物的可能行程安排列表
   */
  List<Itinerary> requestPossibleRoutesForCargo(TrackingId trackingId);

  /**
   * 将货物分配给选定的路线。
   * 
   * @param itinerary  描述所选路线的行程安排
   * @param trackingId 货物跟踪ID
   */
  void assignCargoToRoute(Itinerary itinerary, TrackingId trackingId);

  /**
   * 更改货物的目的地。
   *
   * @param trackingId 货物跟踪ID
   * @param unLocode   新目的地的UN位置代码
   */
  void changeDestination(TrackingId trackingId, UnLocode unLocode);

}
