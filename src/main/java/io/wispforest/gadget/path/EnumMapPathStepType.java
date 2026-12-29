package io.wispforest.gadget.path;


import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record EnumMapPathStepType(Class<?> klass) implements MapPathStepType {
    public static final StreamCodec<ByteBuf, EnumMapPathStepType> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(s -> {
        try {
            return new EnumMapPathStepType(Class.forName(s));
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }, s -> s.klass.getName());

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public Object fromNetwork(String data) {
        return Enum.valueOf((Class) klass, data);
    }

    @Override
    public String toNetwork(Object obj) {
        return ((Enum<?>) obj).name();
    }

    @Override
    public String toPretty(Object obj) {
        return ((Enum<?>) obj).name();
    }

    @Override
    public Type type() {
        return Type.ENUM;
    }
}
