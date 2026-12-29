package io.wispforest.gadget.path;

import io.netty.buffer.ByteBuf;
import net.auoeke.reflect.Accessor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.lang.reflect.Field;

public record FieldPathStep(String className, String fieldName) implements PathStep {
    public static final StreamCodec<ByteBuf, FieldPathStep> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, FieldPathStep::className, ByteBufCodecs.STRING_UTF8, FieldPathStep::fieldName, FieldPathStep::new);
    public static FieldPathStep forField(Field field) {
        return new FieldPathStep(field.getDeclaringClass().getName(), field.getName());
    }

    public String fieldId() {
        return className + "#" + fieldName;
    }

    @Override
    public Object follow(Object o) {
        return Accessor.get(o, fieldName);
    }

    @Override
    public void set(Object o, Object to) {
        Accessor.put(o, fieldName, to);
    }

    @Override
    public Type type() {
        return Type.FIELD;
    }

    @Override
    public String toString() {
        return fieldName;
    }
}
