package com.rhineiris.swordlight.api.event;

import com.rhineiris.swordlight.api.BladeEffectContext;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/**
 * 刀光即将生成 / 已生成时触发，发布在 Forge 事件总线。
 */
public abstract class BladeEffectEvent extends Event {

    private final BladeEffectContext context;

    protected BladeEffectEvent(BladeEffectContext context) {
        this.context = context;
    }

    public BladeEffectContext getContext() {
        return context;
    }

    /** 可取消：取消后不会播放默认刀光粒子。 */
    @Cancelable
    public static final class Pre extends BladeEffectEvent {
        public Pre(BladeEffectContext context) {
            super(context);
        }
    }

    public static final class Post extends BladeEffectEvent {
        public Post(BladeEffectContext context) {
            super(context);
        }
    }
}
