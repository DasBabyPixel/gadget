package io.wispforest.gadget.path;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record ObjectPath(List<PathStep> steps) implements Comparable<ObjectPath> {
    public static final StreamCodec<ByteBuf, ObjectPath> STREAM_CODEC = PathStep.STREAM_CODEC
            .apply(ByteBufCodecs.list())
            .map(ObjectPath::new, ObjectPath::steps);
    public static final ObjectPath EMPTY = new ObjectPath(List.of());

    public ObjectPath {
        steps = List.copyOf(steps);
    }

    public Object follow(Object o) {
        for (PathStep step : steps) {
            o = step.follow(o);
        }

        return o;
    }

    public Object[] toRealPath(Object o) {
        Object[] real = new Object[steps.size() + 1];
        real[0] = o;

        for (int i = 0; i < steps.size(); i++) {
            real[i + 1] = steps.get(i).follow(real[i]);
        }

        return real;
    }

    public void set(Object o, Object to) {
        // TODO ObjectPath is now immutable, need some way to implement use cases of this
        for (int i = 0; i < steps.size() - 1; i++)
            o = steps.get(i).follow(o);

        steps.getLast().set(o, to);
    }

    public String name() {
        return steps.getLast().toString();
    }

    public ObjectPath parent() {
        var newList = this.steps.subList(0, this.steps.size() - 1);
        return new ObjectPath(newList);
    }

    public ObjectPath then(PathStep step) {
        var newSteps = new ArrayList<>(this.steps);
        newSteps.add(step);
        return new ObjectPath(newSteps);
    }

    @Override
    public int compareTo(@NotNull ObjectPath o) {
        for (int i = 0; i < o.steps.size() && i < steps.size(); i++) {
            int compared = steps.get(i).toString().compareTo(o.steps.get(i).toString());

            if (compared != 0)
                return compared;
        }

        return steps.size() - o.steps.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) sb.append('.');

            sb.append(steps.get(i).toString());
        }

        return sb.toString();
    }

    public PathStep last() {
        return steps.getLast();
    }
}
