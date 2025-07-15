package se.citerus.dddsample.infrastructure.messaging.jms;

import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.ObjectMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.citerus.dddsample.application.HandlingEventService;
import se.citerus.dddsample.interfaces.handling.HandlingEventRegistrationAttempt;

import java.lang.invoke.MethodHandles;

/**
 * 处理事件注册尝试消息的消费者类
 * 
 * 这个类是基础设施层的一部分，负责：
 * 1. 监听JMS消息队列中的处理事件注册尝试消息
 * 2. 将接收到的消息委托给应用服务层进行实际的事件注册
 * 3. 在DDD架构中，这体现了基础设施层与应用层的协作
 * 
 * 在货物跟踪系统中，当货物在某个地点被处理（如装载、卸载等）时，
 * 会产生处理事件注册尝试，这些尝试通过消息队列异步处理，
 * 确保系统的高可用性和解耦性。
 */
public class HandlingEventRegistrationAttemptConsumer implements MessageListener {

  // 处理事件应用服务 - 负责实际的业务逻辑处理
  // 这是依赖注入的应用服务，体现了DDD中基础设施层依赖应用层的原则
  private final HandlingEventService handlingEventService;
  
  // 日志记录器 - 用于记录消息处理过程中的信息和错误
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  /**
   * 构造函数 - 通过依赖注入获取处理事件服务
   * 
   * @param handlingEventService 处理事件应用服务，负责执行实际的事件注册业务逻辑
   */
  public HandlingEventRegistrationAttemptConsumer(HandlingEventService handlingEventService) {
    this.handlingEventService = handlingEventService;
  }

  /**
   * JMS消息监听器的核心方法 - 当有新消息到达时自动调用
   * 
   * 这个方法实现了异步消息处理的核心逻辑：
   * 1. 接收JMS消息队列中的处理事件注册尝试消息
   * 2. 解析消息内容，提取处理事件的详细信息
   * 3. 调用应用服务层完成实际的事件注册
   * 4. 处理可能出现的异常情况
   * 
   * @param message JMS消息对象，包含了处理事件注册尝试的信息
   */
  @Override
  public void onMessage(final Message message) {
    try {
      // 将通用的JMS消息转换为对象消息
      // ObjectMessage是JMS中用于传输Java对象的消息类型
      final ObjectMessage om = (ObjectMessage) message;
      
      // 从消息中提取处理事件注册尝试对象
      // 这个对象包含了货物处理事件的所有必要信息
      HandlingEventRegistrationAttempt attempt = (HandlingEventRegistrationAttempt) om.getObject();
      
      // 调用应用服务层注册处理事件
      // 这里体现了基础设施层向应用层的委托，保持了DDD的分层原则
      handlingEventService.registerHandlingEvent(
        attempt.getCompletionTime(),    // 处理完成时间
        attempt.getTrackingId(),        // 货物跟踪ID
        attempt.getVoyageNumber(),      // 航程编号（如果适用）
        attempt.getUnLocode(),          // 联合国地点代码
        attempt.getType()               // 处理事件类型（装载、卸载、接收、报关、提取等）
      );
    } catch (Exception e) {
      // 记录处理消息时发生的任何异常
      // 这确保了即使单个消息处理失败，也不会影响整个系统的运行
      logger.error("处理HandlingEventRegistrationAttempt消息时发生错误", e);
    }
  }
}
