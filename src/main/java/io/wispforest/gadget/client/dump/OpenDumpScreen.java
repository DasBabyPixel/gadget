package io.wispforest.gadget.client.dump;

import com.mojang.blaze3d.platform.InputConstants;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.BasedSliderComponent;
import io.wispforest.gadget.client.gui.BasedVerticalFlowLayout;
import io.wispforest.gadget.client.gui.EventEaterWrapper;
import io.wispforest.gadget.client.gui.NotificationToast;
import io.wispforest.gadget.client.gui.SaveFilePathComponent;
import io.wispforest.gadget.client.gui.SidebarBuilder;
import io.wispforest.gadget.client.gui.framework.ui.base.BaseOwoScreen;
import io.wispforest.gadget.client.gui.framework.ui.component.LabelComponent;
import io.wispforest.gadget.client.gui.framework.ui.component.TextBoxComponent;
import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.container.FlowLayout;
import io.wispforest.gadget.client.gui.framework.ui.container.OverlayContainer;
import io.wispforest.gadget.client.gui.framework.ui.container.ScrollContainer;
import io.wispforest.gadget.client.gui.framework.ui.container.UIContainers;
import io.wispforest.gadget.client.gui.framework.ui.core.Color;
import io.wispforest.gadget.client.gui.framework.ui.core.HorizontalAlignment;
import io.wispforest.gadget.client.gui.framework.ui.core.Insets;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIAdapter;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIGraphics;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.client.gui.framework.ui.core.Surface;
import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;
import io.wispforest.gadget.client.gui.framework.ui.core.VerticalAlignment;
import io.wispforest.gadget.client.gui.framework.util.Observable;
import io.wispforest.gadget.dump.read.DumpedPacket;
import io.wispforest.gadget.dump.read.PacketDumpReader;
import io.wispforest.gadget.util.CancellationToken;
import io.wispforest.gadget.util.CancellationTokenSource;
import io.wispforest.gadget.util.FormattedDumper;
import io.wispforest.gadget.util.ProgressToast;
import io.wispforest.gadget.util.ReactiveUtils;
import io.wispforest.gadget.util.TimeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableLong;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class OpenDumpScreen extends BaseOwoScreen<FlowLayout> {
    private final Screen parent;
    private ProgressToast toast;
    private final PacketDumpReader reader;
    private final Path path;
    private FlowLayout main;
    private BasedSliderComponent timeSlider;
    private TextBoxComponent searchBox;
    private CancellationTokenSource currentSearchToken = null;
    private CancellationTokenSource screenOpenToken;

    private OpenDumpScreen(Screen parent, ProgressToast toast, PacketDumpReader reader, Path path) {
        this.parent = parent;
        this.toast = toast;
        this.reader = reader;
        this.path = path;
    }

    public static void openWithProgress(Screen parent, Path path) {
        ProgressToast toast = ProgressToast.create(Component.translatable("message.gadget.loading_dump"));
        Minecraft client = Minecraft.getInstance();

        toast.follow(
            CompletableFuture.supplyAsync(() -> {
                try {
                    toast.step(Component.translatable("message.gadget.progress.reading_packets"));
                    var reader = new PacketDumpReader(path, toast);

                    if (reader.readError() != null) {
                        new NotificationToast(
                            Component.translatable("message.gadget.dump.error"),
                            Component.translatable("message.gadget.dump.error.desc")
                        ).register();
                    }

                    toast.step(Component.translatable("message.gadget.progress.building_screen"));
                    OpenDumpScreen screen = new OpenDumpScreen(parent, toast, reader, path);
//                    screen.init(client, parent.width, parent.height);
//                    screen.toast = null;

                    return screen;
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            })
            .thenAcceptAsync(client.gui::setScreen, client),
            true);
    }

    @Override
    protected @NotNull OwoUIAdapter<FlowLayout> createAdapter() {
        return OwoUIAdapter.create(this, UIContainers::verticalFlow);
    }

    @Override
    protected void init() {
        if (screenOpenToken == null || screenOpenToken.token().cancelled())
            screenOpenToken = new CancellationTokenSource();

        super.init();
    }

    @Override
    protected void build(FlowLayout rootComponent) {
        rootComponent
            .horizontalAlignment(HorizontalAlignment.CENTER)
            .verticalAlignment(VerticalAlignment.CENTER)
            .surface(Surface.VANILLA_TRANSLUCENT);

        this.main = new BasedVerticalFlowLayout(Sizing.fill(100), Sizing.content());
        ScrollContainer<FlowLayout> scroll = UIContainers.verticalScroll(Sizing.fill(95), Sizing.fill(90), this.main)
            .scrollbar(ScrollContainer.Scrollbar.flat(Color.ofArgb(0xA0FFFFFF)));

        searchBox = UIComponents.textBox(Sizing.fill(95));
        searchBox.onChanged().subscribe(text -> rebuild(text, currentTime()));
        searchBox.margins(Insets.bottom(3));
        searchBox.setMaxLength(1000);

        rootComponent.keyPress().subscribe((input) -> {
            if (input.key() != InputConstants.KEY_F || !input.hasControlDown())
                return false;

            uiAdapter.owo$renderState().rootComponent.focusHandler().focus(searchBox, UIComponent.FocusSource.MOUSE_CLICK
            );

            return true;
        });

        timeSlider = new BasedSliderComponent(Sizing.fill(95));
        timeSlider
            .tooltipFactory(value -> Component.nullToEmpty(TimeUtil.toHMS(currentTime(value) - reader.startTime())))
            .message(unused -> Component.nullToEmpty(TimeUtil.toHMS(currentTime() - reader.startTime())));
        timeSlider.onChanged().subscribe(value -> {
            rebuild(searchBox.getValue(), currentTime());
        });

        rootComponent
            .child(searchBox);

        if (reader.endTime() > reader.startTime())
            rootComponent.child(timeSlider);

        rootComponent
            .child(scroll
                .child(this.main)
                .margins(Insets.top(5)));

        this.main.padding(Insets.of(15));

        rebuild("", reader.startTime());

        SidebarBuilder sidebar = new SidebarBuilder();

        FlowLayout infoButton = new SidebarBuilder.Button(Component
                .translatable("text.gadget.info")
                .withStyle(Style.EMPTY
                        .withColor(TextColor.BLUE)
                        .withFont(new FontDescription.Resource(Gadget.id("monocraft")))), Component.empty()) {
            private int totalComponents = -1;
            private int frameNumber = 11;

            @Override
            public void drawTooltip(OwoUIGraphics ctx, int mouseX, int mouseY, float partialTicks, float delta) {
                frameNumber++;

                if (!this.shouldDrawTooltip(mouseX, mouseY)) return;

                if (frameNumber > 9) {
                    frameNumber = 0;

                    MutableInt total = new MutableInt();
                    uiAdapter.rootComponent.forEachDescendant(c -> total.increment());
                    totalComponents = total.getValue();
                }

                List<ClientTooltipComponent> tooltip = new ArrayList<>();

                tooltip.add(ClientTooltipComponent.create(Component
                        .translatable("text.gadget.info.fps", Component
                                .literal(String.valueOf(minecraft.getFps()))
                                .withColor(TextColor.WHITE))
                        .withColor(TextColor.GRAY)
                        .getVisualOrderText()));

                tooltip.add(ClientTooltipComponent.create(Component
                        .translatable("text.gadget.info.total_components", Component
                                .literal(String.valueOf(totalComponents))
                                .withColor(TextColor.WHITE))
                        .withColor(TextColor.GRAY)
                        .getVisualOrderText()));

                tooltip.add(ClientTooltipComponent.create(Component
                        .translatable("text.gadget.info.total_packets", Component
                                .literal(String.valueOf(reader.packets().size()))
                                .withColor(TextColor.WHITE))
                        .withColor(TextColor.GRAY)
                        .getVisualOrderText()));

                tooltip.add(ClientTooltipComponent.create(Component
                        .translatable("text.gadget.info.packets_on_screen", Component
                                .literal(String.valueOf(main.children().size()))
                                .withColor(TextColor.WHITE))
                        .withColor(TextColor.GRAY)
                        .getVisualOrderText()));

                ctx.drawTooltip(minecraft.font, mouseX, mouseY, tooltip);
            }
        };

        sidebar.layout().child(infoButton);

        sidebar.button(Component
                .translatable("text.gadget.stats")
                .withStyle(Style.EMPTY
                        .withColor(TextColor.YELLOW)
                        .withFont(new FontDescription.Resource(Gadget.id("monocraft")))), Component.translatable("text.gadget.stats.tooltip"), (mouseX, mouseY) -> {
            ProgressToast toast = ProgressToast.create(Component.translatable("message.gadget.loading_dump_stats"));

            toast.follow(
                CompletableFuture.supplyAsync(() -> {
                        toast.step(Component.translatable("message.gadget.progress.calculating_data"));

                        return new DumpStatsScreen(this, reader, toast);
                    })
                    .thenAcceptAsync(minecraft.gui::setScreen, minecraft),
                true);
        });

        sidebar.button(Component
                .translatable("text.gadget.export_button")
                .withStyle(Style.EMPTY
                        .withColor(0x8A2BE2)
                        .withFont(new FontDescription.Resource(Gadget.id("monocraft")))), Component.translatable("text.gadget.export_button.tooltip"), (mouseX, mouseY) -> openExportModal());

        rootComponent.child(sidebar.layout());

        toast.step(Component.translatable("message.gadget.progress.mounting_components"));
    }

    @Override
    public void removed() {
        super.removed();

        if (screenOpenToken != null)
            screenOpenToken.cancel();
    }

    private long currentTime(double value) {
        return (long) Mth.lerp(value, reader.startTime(), reader.endTime());
    }

    private long currentTime() {
        return currentTime(timeSlider.value());
    }

    private void dumpTextToFile(Path savePath, List<DumpedPacket> packets) {
        try {
            var os = Files.newOutputStream(savePath);
            var bos = new BufferedOutputStream(os);
            var printStream = new PrintStream(bos, true, StandardCharsets.UTF_8.name());
            FormattedDumper dumper = new FormattedDumper(printStream);

            ProgressToast toast = ProgressToast.create(Component.translatable("text.gadget.export.exporting_packet_dump"));
            dumper.write(0, "Packet dump " + this.path.getFileName().toString());
            dumper.write(0, "Search text is " + searchBox.getValue());
            dumper.write(0, packets.size() + " total packets");
            dumper.write(0, "");

            MutableLong progress = new MutableLong();

            toast.force();
            toast.followProgress(progress::getValue, packets.size());
            toast.follow(CompletableFuture.runAsync(() -> {
                for (var packet : packets) {
                    reader.dumpPacketToText(packet, dumper, 0);
                    progress.increment();
                    screenOpenToken.token().throwIfCancelled();
                }

                try {
                    bos.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }), false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void openExportModal() {
        FlowLayout exportModal = UIContainers.verticalFlow(Sizing.content(), Sizing.content());
        CancellationTokenSource tokSource = new CancellationTokenSource();
        var exportOverlay = new OverlayContainer<>(new EventEaterWrapper<>(exportModal)) {
            @Override
            public void dismount(DismountReason reason) {
                super.dismount(reason);

                if (reason != DismountReason.REMOVED) return;

                tokSource.cancel();
            }
        };

        exportModal
            .surface(Surface.DARK_PANEL)
            .padding(Insets.of(8));

        exportModal.child(UIComponents
                .label(Component.translatable("text.gadget.export.packet_dump").withStyle(ChatFormatting.BOLD))
            .margins(Insets.bottom(4)));

        SaveFilePathComponent savePath = new SaveFilePathComponent(
            "Export packet dump",
            path.toString() + ".txt")
            .pattern("*.txt")
            .filterDescription("Plain Text file");

        LabelComponent progressLabel = UIComponents.label(Component
                .translatable("text.gadget.export.gather_progress", 0)
                .withColor(TextColor.GRAY));
        Observable<Integer> count = Observable.of(0);

        ReactiveUtils.throttle(count, TimeUnit.MILLISECONDS.toNanos(100), minecraft)
            .observe(progress ->
                progressLabel.text(Component.translatable("text.gadget.export.gather_progress", progress)));


        CompletableFuture<List<DumpedPacket>> collected = CompletableFuture.supplyAsync(() ->
            reader.collectFor(searchBox.getValue(), currentTime(), Integer.MAX_VALUE, count::set, tokSource.token()));

        exportModal.child(UIContainers.horizontalFlow(Sizing.content(), Sizing.content())
            .child(UIComponents.label(Component.translatable("text.gadget.export.output_path")))
            .child(savePath)
            .verticalAlignment(VerticalAlignment.CENTER)
        );

        exportModal.child(progressLabel);

        var button = UIComponents.button(Component.translatable("text.gadget.export.export_button"), b -> {
            tokSource.token().throwIfCancelled();
            exportOverlay.remove();

            dumpTextToFile(Path.of(savePath.path().get()), collected.join());
        });

        button.active(false);
        collected.whenCompleteAsync((r, t) -> {
            if (t != null) {
                exportModal.child(exportModal.children().size() - 1, UIComponents.label(Component
                        .translatable("text.gadget.export.error")
                        .withColor(TextColor.RED)));
                Gadget.LOGGER.error("Error occured while gathering packets for export", t);
            } else {
                button.active(true);
            }
        }, minecraft);

        exportModal.child(button);

        uiAdapter.rootComponent.child(exportOverlay);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.key() == InputConstants.KEY_E && input.hasControlDown()) {
            openExportModal();

            return true;
        }

        if (input.key() == InputConstants.KEY_ESCAPE) {
            for (UIComponent rootChild : uiAdapter.rootComponent.children()) {
                if (rootChild instanceof OverlayContainer<?> overlay && overlay.closeOnClick()) {
                    overlay.remove();
                    return true;
                }
            }
        }

        return super.keyPressed(input);
    }

    private void rebuild(String searchText, long time) {
        if (currentSearchToken != null)
            currentSearchToken.cancel();

        currentSearchToken = new CancellationTokenSource();
        CancellationToken token = currentSearchToken.token();

        CompletableFuture.supplyAsync(() -> {
                    List<UIComponent> neededComponents = new ArrayList<>();

            for (var packet : reader.collectFor(searchText, time, 300, unused -> {}, token)) {
                token.throwIfCancelled();
                neededComponents.add(packet.get(RenderedPacketComponent.KEY).component());
            }

            return neededComponents;
        })
            .thenAcceptAsync(components -> {
                main.configure(a -> {
                    main.clearChildren();
                    main.children(components);
                });
            }, minecraft)
            .whenComplete((r, t) -> {
                if (t != null) {
                    if (t.getCause() instanceof CancellationException) return;

                    Gadget.LOGGER.error("Search failed!", t);
                }
            });
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
