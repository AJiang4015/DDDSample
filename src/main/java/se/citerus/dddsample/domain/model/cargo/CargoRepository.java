package se.citerus.dddsample.domain.model.cargo;

import java.util.List;

/**
 * 货物仓储接口。
 * 定义了货物聚合的持久化操作，遵循DDD中的仓储模式。
 */
public interface CargoRepository {

  /**
   * 使用给定的ID查找货物。
   *
   * @param trackingId 跟踪ID
   * @return 如果找到则返回货物，否则返回{@code null}
   */
  Cargo find(TrackingId trackingId);

  /**
   * 查找所有货物。
   *
   * @return 所有货物列表
   */
  List<Cargo> getAll();

  /**
   * 保存给定的货物。
   *
   * @param cargo 要保存的货物
   */
  void store(Cargo cargo);

  /**
   * @return 唯一生成的跟踪ID
   */
  TrackingId nextTrackingId();

}
