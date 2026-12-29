package io.wispforest.gadget.client.nbt;

import io.wispforest.gadget.client.gui.GuiUtil;
import io.wispforest.gadget.client.gui.SubObjectContainer;
import io.wispforest.gadget.client.gui.framework.ui.component.LabelComponent;
import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.container.FlowLayout;
import io.wispforest.gadget.client.gui.framework.ui.container.UIContainers;
import io.wispforest.gadget.client.gui.framework.ui.core.Insets;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.mixin.TagTypesAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import org.jetbrains.annotations.Nullable;

public class NbtDataIsland extends FlowLayout {
    private final Map<NbtPath, WidgetData> elements = new HashMap<>();

    final CompoundTag data;
    final @Nullable Consumer<CompoundTag> reloader;

    public NbtDataIsland(CompoundTag data, @Nullable Consumer<CompoundTag> reloader) {
        super(Sizing.content(), Sizing.content(), Algorithm.VERTICAL);

        this.data = data;
        this.reloader = reloader;

        for (String key : data.keySet()) {
            makeComponent(new NbtPath(new String[] {key}), data.get(key));
        }
    }

    void makeComponent(NbtPath path, Tag element) {
        FlowLayout full = UIContainers.verticalFlow(Sizing.content(), Sizing.content());
        FlowLayout row = UIContainers.horizontalFlow(Sizing.content(), Sizing.content());
        full.child(row);

        var parentContainer = subContainerOf(path.parent());
        WidgetData widgetData = new WidgetData();
        widgetData.fullContainer = full;

        WidgetData old = elements.get(path);
        int idx = parentContainer.children().size();

        if (parentContainer instanceof SubObjectContainer subObj)
            idx = subObj.collapsibleChildren().size();

        if (old != null) {
            int newIdx = parentContainer.children().indexOf(old.fullContainer);

            if (newIdx != -1)
                idx = newIdx;

            parentContainer.removeChild(old.fullContainer);
            elements.entrySet().removeIf(entry -> entry.getKey().startsWith(path));
        }

        elements.put(path, widgetData);

        MutableComponent rowText = Component.literal("");
        LabelComponent label = UIComponents.label(rowText);

        row.child(label);

        rowText.append(typeText(element.getType(), DisplayType.SHORT));
        rowText.append(" " + path.name() + " ");

        if (element instanceof StringTag string) {
            rowText.append(Component.literal("= ")
                .withStyle(ChatFormatting.GRAY));

            if (reloader != null) {
                row.child(new PrimitiveEditorWidget(this, path, string.asString(), StringTag::valueOf));
            } else {
                rowText.append(Component.literal( string.asString() + " ")
                    .withStyle(ChatFormatting.GRAY));
            }
        } else if (element instanceof NumericTag number) {
            rowText.append(Component.literal("= ")
                .withStyle(ChatFormatting.GRAY));

            if (reloader != null) {
                row.child(new PrimitiveEditorWidget(this, path, number.box(), text -> {
                    if (number instanceof ByteTag)
                        return ByteTag.valueOf(Byte.parseByte(text));
                    else if (number instanceof ShortTag)
                        return ShortTag.valueOf(Short.parseShort(text));
                    else if (number instanceof IntTag)
                        return IntTag.valueOf(Integer.parseInt(text));
                    else if (number instanceof LongTag)
                        return LongTag.valueOf(Long.parseLong(text));
                    else if (number instanceof FloatTag)
                        return FloatTag.valueOf(Float.parseFloat(text));
                    else if (number instanceof DoubleTag)
                        return DoubleTag.valueOf(Double.parseDouble(text));
                    else
                        throw new IllegalStateException("Unknown AbstractNbtNumber type!");
                }));
            } else {
                rowText.append(Component.literal( number.box() + " ")
                    .withStyle(ChatFormatting.GRAY));
            }
        } else if (element instanceof CompoundTag compound) {
            widgetData.subContainer = new SubObjectContainer(unused -> {}, unused -> {});

            row.child(widgetData.subContainer.getSpinnyBoi());

            full.child(widgetData.subContainer);

            for (String key : compound.keySet()) {
                Tag sub = compound.get(key);
                var subPath = path.then(key);

                makeComponent(subPath, sub);
            }

            if (reloader != null) {
                var plusLabel = UIComponents.label(Component.nullToEmpty("+ "));

                GuiUtil.semiButton(plusLabel, (mouseX, mouseY) ->
                    typeSelector(
                        (int) (plusLabel.x() + mouseX),
                        (int) (plusLabel.y() + mouseY),
                        type -> widgetData.subContainer.child(new KeyAdderWidget(this, path, type, unused -> true)))
                );

                row.child(plusLabel);
            }
        } else if (element instanceof CollectionTag list) {
            widgetData.subContainer = new SubObjectContainer(unused -> {}, unused -> {});

            row.child(widgetData.subContainer.getSpinnyBoi());

            full.child(widgetData.subContainer);

            for (int i = 0; i < list.size(); i++) {
                Tag sub = list.get(i);
                var subPath = path.then(String.valueOf(i));

                makeComponent(subPath, sub);
            }

            if (reloader != null) {
                var plusLabel = UIComponents.label(Component.nullToEmpty("+ "));
                Predicate<String> nameVerifier = name -> {
                    try {
                        var index = Integer.parseInt(name);

                        return index <= list.size();
                    } catch (NumberFormatException nfe) {
                        return false;
                    }
                };

                GuiUtil.semiButton(plusLabel, (mouseX, mouseY) -> {
                    if (list instanceof ListTag) {
                        typeSelector(
                            (int) (plusLabel.x() + mouseX),
                            (int) (plusLabel.y() + mouseY),
                            type -> widgetData.subContainer.child(new KeyAdderWidget(this, path, type, nameVerifier)));
                    } else if (list instanceof ByteArrayTag) {
                        widgetData.subContainer.child(
                            new KeyAdderWidget(this, path, ByteTag.TYPE, nameVerifier));
                    } else if (list instanceof IntArrayTag) {
                        widgetData.subContainer.child(
                            new KeyAdderWidget(this, path, IntTag.TYPE, nameVerifier));
                    } else if (list instanceof LongArrayTag) {
                        widgetData.subContainer.child(
                            new KeyAdderWidget(this, path, LongTag.TYPE, nameVerifier));
                    }
                });

                row.child(plusLabel);
            }
        }

        FlowLayout target = subContainerOf(path.parent());

        if (reloader != null) {
            var crossLabel = UIComponents.label(Component.literal("❌"));
            GuiUtil.semiButton(crossLabel, () -> {
                path.remove(data);
                reloader.accept(data);
                target.removeChild(full);
                elements.entrySet().removeIf(entry -> entry.getKey().startsWith(path));
            });
            crossLabel.margins(Insets.right(5));
            row.child(crossLabel);
        }

        var copyLabel = UIComponents.label(Component.literal("C"));
        copyLabel.tooltip(Component.translatable("chat.copy.click"));
        GuiUtil.semiButton(copyLabel, () -> {
             Minecraft.getInstance().keyboardHandler.setClipboard(path.follow(data).toString());
        });
        row.child(copyLabel);

        row
            .margins(Insets.both(0, 2))
            .allowOverflow(true);

        target.child(idx, full);
    }

    public void typeSelector(int mouseX, int mouseY, Consumer<TagType<?>> consumer) {
        if (this.reloader == null) {
            throw new IllegalStateException("Tried to open type selector with read-only NBT island!");
        }

        var dropdown = GuiUtil.contextMenu(GuiUtil.root(this), mouseX, mouseY);

        for (TagType<?> type : TagTypesAccessor.getTYPES()) {
            dropdown.button(typeText(type, DisplayType.FULL),
                unused -> consumer.accept(type));
        }
    }

    private static MutableComponent c(String u, TextColor c) {
        return Component.literal(u).withColor(c);
    }

    private static MutableComponent c(String u, int c) {
        return Component.literal(u).withColor(c);
    }

    private static MutableComponent c(String u, String rem, TextColor c) {
        return Component.literal(u).withColor(c).append(rem);
    }

    private static MutableComponent c(String u, String rem, int c) {
        return Component.literal(u).withColor(c).append(rem);
    }

    private static MutableComponent c(String u1, String rem1, String u2, String rem2, int c) {
        return Component.literal(u1).withColor(c).append(rem1).append(Component.literal(u2).withColor(c)).append(rem2);
    }

    MutableComponent typeText(TagType<?> type, DisplayType displayType) {
        return switch (displayType) {
            case SHORT -> {
                if (type == CompoundTag.TYPE) {
                    yield c("c", 0x0197F6);
                } else if (type == ListTag.TYPE) {
                    yield c("L", 0x1560BD);
                } else if (type == ByteArrayTag.TYPE) {
                    yield c("ba", 0x3A7CA5);
                } else if (type == IntArrayTag.TYPE) {
                    yield c("ia", 0x0047AB);
                } else if (type == LongArrayTag.TYPE) {
                    yield c("la", 0x74B3CE);
                } else if (type == StringTag.TYPE) {
                    yield c("s", 0xFFFF00);
                } else if (type == ByteTag.TYPE) {
                    yield c("b", 0x03C04A);
                } else if (type == ShortTag.TYPE) {
                    yield c("s", 0x597D35);
                } else if (type == IntTag.TYPE) {
                    yield c("i", 0x00FF00);
                } else if (type == LongTag.TYPE) {
                    yield c("l", 0x03AC13);
                } else if (type == FloatTag.TYPE) {
                    yield c("f", 0xED7014);
                } else if (type == DoubleTag.TYPE) {
                    yield c("d", 0xEC9706);
                } else if (type == EndTag.TYPE) {
                    yield c("e", TextColor.GRAY);
                }
                yield c("u", TextColor.DARK_GRAY);
            }
            case FULL -> {
                if (type == CompoundTag.TYPE) {
                    yield c("c", "ompound", 0x0197F6);
                } else if (type == ListTag.TYPE) {
                    yield c("L", "ist", 0x1560BD);
                } else if (type == ByteArrayTag.TYPE) {
                    yield c("b", "yte ", "a", "rray", 0x3A7CA5);
                } else if (type == IntArrayTag.TYPE) {
                    yield c("i", "nt ", "a", "rray", 0x0047AB);
                } else if (type == LongArrayTag.TYPE) {
                    yield c("l", "ong ", "a", "rray", 0x74B3CE);
                } else if (type == StringTag.TYPE) {
                    yield c("s", "string", 0xFFFF00);
                } else if (type == ByteTag.TYPE) {
                    yield c("b", "yte", 0x03C04A);
                } else if (type == ShortTag.TYPE) {
                    yield c("s", "hort", 0x597D35);
                } else if (type == IntTag.TYPE) {
                    yield c("i", "nt", 0x00FF00);
                } else if (type == LongTag.TYPE) {
                    yield c("l", "ong", 0x03AC13);
                } else if (type == FloatTag.TYPE) {
                    yield c("f", "loat", 0xED7014);
                } else if (type == DoubleTag.TYPE) {
                    yield c("d", "ouble", 0xEC9706);
                } else if (type == EndTag.TYPE) {
                    yield c("e", "nd", TextColor.GRAY);
                }
                yield c("u", "nknown", TextColor.DARK_GRAY);
            }
        };
    }

    enum DisplayType {
        SHORT, FULL
    }

    public void reloadPath(NbtPath path) {
        if (path.steps().length == 0) {
            clearChildren();

            for (String key : data.keySet()) {
                makeComponent(new NbtPath(new String[] {key}), data.get(key));
            }
        } else {
            makeComponent(path, path.follow(data));
        }
    }

    private FlowLayout subContainerOf(NbtPath path) {
        if (path.steps().length == 0)
            return this;
        else
            return elements.get(path).subContainer;
    }

    private static class WidgetData {
        private FlowLayout fullContainer;
        private SubObjectContainer subContainer;

    }

}
