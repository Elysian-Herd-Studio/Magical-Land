package top.elysianherd.magicaland.client.render;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.util.BufferAllocator;

final class EffectBuffer extends BufferAllocator {
    EffectBuffer(int size) {
        super(size);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> close());
    }

    void discard() {
        // reset 仅回收已提交的批次，异常中断的顶点需要先取出。
        var pending = getAllocated();
        if (pending != null) pending.close();
        reset();
    }
}
