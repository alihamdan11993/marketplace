package webkul.opencart.mobikul.eventbus

import org.greenrobot.eventbus.EventBus

object GlobalEventBus {
    val mEventBus: EventBus? = EventBus.getDefault()
}