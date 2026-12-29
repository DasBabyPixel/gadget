package io.wispforest.gadget.path;

import com.google.common.collect.Iterators;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;

public record IndexPathStep(int idx) implements PathStep {
    public static final StreamCodec<ByteBuf, IndexPathStep> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(IndexPathStep::new, IndexPathStep::idx);
    @Override
    public Object follow(Object o) {
        if (o instanceof Map<?, ?> map)
            o = map.entrySet();

        if (o.getClass().isArray()) {
            return Array.get(o, idx);
        } else if (o instanceof Iterable<?> iter) {
            return Iterators.get(iter.iterator(), idx);
        } else {
            throw new UnsupportedOperationException("Tried to use an IndexPathStep on a non-iterable object!");
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public void set(Object o, Object to) {
        if (o instanceof Map<?, ?> map)
            o = map.entrySet();

        if (o.getClass().isArray()) {
            Array.set(o, idx, to);
        } else if (o instanceof List<?> list) {
            ((List<Object>) list).set(idx, to);
        } else {
            throw new UnsupportedOperationException("Tried to set an IndexPathStep on a non-list object!");
        }
    }

    @Override
    public Type type() {
        return Type.INDEX;
    }

    @Override
    public String toString() {
        return String.valueOf(idx);
    }
}
