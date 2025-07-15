package se.citerus.dddsample.domain.model.handling;

import se.citerus.dddsample.domain.model.cargo.TrackingId;
import se.citerus.dddsample.domain.shared.ValueObject;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 货物的处理历史。
 * 这是一个值对象，包含货物的所有处理事件记录。
 */
public class HandlingHistory implements ValueObject<HandlingHistory> {

    private final List<HandlingEvent> handlingEvents; // 处理事件列表

    public static final HandlingHistory EMPTY = new HandlingHistory(Collections.<HandlingEvent>emptyList()); // 空处理历史

    /**
     * 构造函数。
     * 
     * @param handlingEvents 处理事件集合
     */
    public HandlingHistory(Collection<HandlingEvent> handlingEvents) {
        Objects.requireNonNull(handlingEvents, "Handling events are required");

        this.handlingEvents = new ArrayList<>(handlingEvents);
    }

    /**
     * 获取按完成时间排序的不重复处理事件列表。
     * 
     * @return 按完成时间排序的不重复处理事件列表
     */
    public List<HandlingEvent> distinctEventsByCompletionTime() {
        final List<HandlingEvent> ordered = new ArrayList<>(
                new HashSet<>(handlingEvents));
        ordered.sort(BY_COMPLETION_TIME_COMPARATOR);
        return Collections.unmodifiableList(ordered);
    }

    /**
     * 获取最近完成的处理事件。
     * 
     * @return 最近完成的处理事件，如果处理历史为空则返回null
     */
    public HandlingEvent mostRecentlyCompletedEvent() {
        final List<HandlingEvent> distinctEvents = distinctEventsByCompletionTime();
        if (distinctEvents.isEmpty()) {
            return null;
        } else {
            return distinctEvents.get(distinctEvents.size() - 1);
        }
    }

    /**
     * 过滤处理历史事件，移除与指定货物无关的事件。
     * 
     * @param trackingId 要过滤事件的货物跟踪ID
     * @return 包含匹配指定跟踪ID事件的新处理历史
     */
    public HandlingHistory filterOnCargo(TrackingId trackingId) {
        List<HandlingEvent> events = handlingEvents.stream()
                .filter(he -> he.cargo().trackingId().sameValueAs(trackingId))
                .collect(Collectors.toList());
        return new HandlingHistory(events);
    }

    @Override
    public boolean sameValueAs(HandlingHistory other) {
        return other != null && this.handlingEvents.equals(other.handlingEvents);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        final HandlingHistory other = (HandlingHistory) o;
        return sameValueAs(other);
    }

    @Override
    public int hashCode() {
        return handlingEvents.hashCode();
    }

    private static final Comparator<HandlingEvent> BY_COMPLETION_TIME_COMPARATOR = Comparator
            .comparing(HandlingEvent::completionTime);

}
