package io.wispforest.gadget.path;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Map;

public record MapPathStep(MapPathStepType mapType, String key) implements PathStep {
    public static final StreamCodec<ByteBuf, MapPathStep> STREAM_CODEC = StreamCodec.composite(MapPathStepType.STREAM_CODEC, MapPathStep::mapType, ByteBufCodecs.STRING_UTF8, MapPathStep::key, MapPathStep::new);
    @SuppressWarnings("unchecked")
    @Override
    public Object follow(Object o) {
        if (!(o instanceof Map<?, ?> map))
            throw new UnsupportedOperationException("Tried to use MapPathStep on non-map!");

        var basedMap = (Map<Object, ?>) map;

        return basedMap.get(mapType.fromNetwork(key));
    }

    @SuppressWarnings("unchecked")
    @Override
    public void set(Object o, Object to) {
        if (!(o instanceof Map<?, ?> map))
            throw new UnsupportedOperationException("Tried to use MapPathStep on non-map!");

        var basedMap = (Map<Object, Object>) map;

        basedMap.put(mapType.fromNetwork(key), to);
    }

    @Override
    public Type type() {
        return Type.MAP;
    }

    @Override
    public String toString() {
        return "[" + mapType.toPretty(mapType.fromNetwork(key)) + "]";
    }
}
