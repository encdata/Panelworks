package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class OreGridScreen extends Screen {
    private final OreMenuLayouts.Preset preset;
    private final Consumer<OreGridScreen> build;
    private final ResourceLocation fontId;
    private final BodySlot bodySlot = new BodySlot();
    private final OreScrollbar scrollbar = new OreScrollbar(0, 0, 6, 20, OreScrollbar.Axis.VERTICAL,
            value -> {
                scrollOffset = value;
                placeBody();
            });
    private final List<AbstractWidget> bodyWidgets = new ArrayList<>();
    private final List<AbstractWidget> chromeWidgets = new ArrayList<>();
    private final Set<Integer> heldOpeningKeys = new HashSet<>();
    private OreMenuLayouts.Options options = OreMenuLayouts.Options.DEFAULT;
    private OreGrid body = new OreGrid(1, 1);
    private LayoutElement bodyContent = body;
    private LayoutElement activeBody = body;
    private LayoutElement header;
    private LayoutElement sidebar;
    private LayoutElement preview;
    private LayoutElement footer;
    private OreMenuLayout layout;
    private ScreenRectangle panel = new ScreenRectangle(0, 0, 1, 1);
    private ScreenRectangle viewport = new ScreenRectangle(0, 0, 1, 1);
    private Supplier<ScreenRectangle> anchor;
    private Runnable closeAction;
    private GuiEventListener pointerTarget;
    private int preferredWidth;
    private int preferredHeight;
    private int aspectWidth;
    private int aspectHeight;
    private int scrollOffset;
    private int contentHeight;
    private boolean initialized;
    private boolean building;
    private Font uiFont;

    public OreGridScreen(Component title, OreMenuLayouts.Preset preset, Consumer<OreGridScreen> build) {
        this(title, Style.DEFAULT_FONT, preset, build);
    }

    public OreGridScreen(Component title, ResourceLocation fontId, OreMenuLayouts.Preset preset,
                         Consumer<OreGridScreen> build) {
        super(title);
        this.preset = Objects.requireNonNull(preset);
        this.build = Objects.requireNonNull(build);
        this.fontId = Objects.requireNonNull(fontId);
        if (preset == OreMenuLayouts.Preset.MODAL) options = options.padding(8).gap(4).headerHeight(20);
    }

    public Font font() {
        Font base = font == null ? Minecraft.getInstance().font : font;
        return uiFont == null ? OreFonts.font(base, fontId) : uiFont;
    }
    public OreGrid body() { return body; }
    public OreMenuLayout layout() { return layout; }

    public OreGridScreen anchor(Supplier<ScreenRectangle> anchor) {
        this.anchor = Objects.requireNonNull(anchor);
        if (initialized) repositionElements();
        return this;
    }

    public OreGridScreen size(int width, int height) {
        if (width < 1 || height < 1) throw new IllegalArgumentException("menu size must be positive");
        preferredWidth = width;
        preferredHeight = height;
        if (initialized) repositionElements();
        return this;
    }

    public OreGridScreen aspectRatio(int width, int height) {
        if (width < 1 || height < 1) throw new IllegalArgumentException("aspect ratio must be positive");
        aspectWidth = width;
        aspectHeight = height;
        if (initialized) repositionElements();
        return this;
    }

    public OreGridScreen options(OreMenuLayouts.Options options) {
        this.options = Objects.requireNonNull(options);
        if (initialized) {
            chromeWidgets.forEach(this::removeWidget);
            chromeWidgets.clear();
            composeLayout();
            registerMenuWidgets();
            placeWidgetOrder();
            repositionElements();
        }
        return this;
    }

    public OreGridScreen closeAction(Runnable closeAction) {
        this.closeAction = Objects.requireNonNull(closeAction);
        return this;
    }

    public void body(OreGrid body) {
        this.body = Objects.requireNonNull(body);
        bodyContent = body;
        if (initialized) reflow();
    }

    public void body(LayoutElement body) {
        bodyContent = Objects.requireNonNull(body);
        if (body instanceof OreGrid grid) this.body = grid;
        if (initialized) reflow();
    }

    public void header(LayoutElement header) {
        requireBuildTime();
        if (preset == OreMenuLayouts.Preset.ANCHORED) throw new IllegalStateException("anchored menus only have a body");
        this.header = Objects.requireNonNull(header);
    }

    public void sidebar(LayoutElement sidebar) {
        requireBuildTime();
        if (preset != OreMenuLayouts.Preset.SETTINGS) throw new IllegalStateException("sidebar belongs to settings menus");
        this.sidebar = Objects.requireNonNull(sidebar);
    }

    public void preview(LayoutElement preview) {
        requireBuildTime();
        if (preset != OreMenuLayouts.Preset.SPLIT) throw new IllegalStateException("preview belongs to split menus");
        this.preview = Objects.requireNonNull(preview);
    }

    public void footer(LayoutElement footer) {
        requireBuildTime();
        if (preset == OreMenuLayouts.Preset.ANCHORED) throw new IllegalStateException("anchored menus only have a body");
        this.footer = Objects.requireNonNull(footer);
    }

    private void requireBuildTime() {
        if (initialized && !building) throw new IllegalStateException("replace menu regions in the build callback");
    }

    @Override
    protected void init() {
        initialized = false;
        building = true;
        bodyWidgets.clear();
        chromeWidgets.clear();
        heldOpeningKeys.clear();
        body = new OreGrid(1, 1);
        bodyContent = body;
        activeBody = body;
        uiFont = OreFonts.font(font, fontId);
        header = defaultHeader();
        sidebar = SpacerElement.width(0);
        preview = SpacerElement.width(0);
        OreButton back = new OreButton(0, 0, 100, 24, Component.translatable("gui.back"),
                OreUiPalette.GENERAL, ignored -> onClose());
        back.setFont(font());
        footer = back;
        rememberHeldConfirmKeys();
        build.accept(this);
        composeLayout();
        registerMenuWidgets();
        addWidget(scrollbar);
        addRenderableOnly((graphics, mouseX, mouseY, partialTick) -> renderMenu(graphics, mouseX, mouseY, partialTick));
        building = false;
        initialized = true;
        repositionElements();
    }

    private LayoutElement defaultHeader() {
        OreLabel label = new OreLabel(font(), 0, 0, 180, 20, title);
        label.setCentered(true);
        return label;
    }

    private void rememberHeldConfirmKeys() {
        long window = minecraft.getWindow().getWindow();
        for (int key : new int[] {GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE}) {
            if (InputConstants.isKeyDown(window, key)) heldOpeningKeys.add(key);
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        this.width = width;
        this.height = height;
        rebuildWidgets();
    }

    private void composeLayout() {
        if (preset == OreMenuLayouts.Preset.SPLIT && width < 620) {
            OreGrid stacked = new OreGrid(2, 1).gaps(0, options.gap())
                    .row(0, OreGrid.Track.flex(1, 1, Integer.MAX_VALUE))
                    .row(1, OreGrid.Track.flex(1, 1, Integer.MAX_VALUE));
            OreGrid.Cell fill = OreGrid.Cell.DEFAULT.align(OreGrid.Alignment.STRETCH, OreGrid.Alignment.STRETCH);
            stacked.add(bodyContent, 0, 0, fill);
            stacked.add(preview, 1, 0, fill);
            activeBody = stacked;
            layout = OreMenuLayouts.simple(header, bodySlot, footer, options);
            return;
        }
        activeBody = bodyContent;
        layout = switch (preset) {
            case SETTINGS -> OreMenuLayouts.settings(header, sidebar, bodySlot, footer, options);
            case SIMPLE -> OreMenuLayouts.simple(header, bodySlot, footer, options);
            case SPLIT -> OreMenuLayouts.split(header, preview, bodySlot, footer, options);
            case MODAL -> OreMenuLayouts.modal(header, bodySlot, footer, options);
            case ANCHORED -> OreMenuLayouts.anchored(bodySlot, options.padding(2).gap(0));
        };
    }

    private void registerMenuWidgets() {
        layout.grid().visitChildren(child -> {
            if (child == bodySlot) return;
            applyUiFont(child);
            child.visitWidgets(widget -> {
                applyUiFont(widget);
                chromeWidgets.add(widget);
                addWidget(widget);
            });
        });
    }

    @Override
    protected void repositionElements() {
        if (!initialized || layout == null) return;
        pointerTarget = null;
        setDragging(false);
        boolean compact = preset == OreMenuLayouts.Preset.MODAL || preset == OreMenuLayouts.Preset.ANCHORED;
        int maxWidth = Math.max(1, width - 24);
        int maxHeight = Math.max(1, height - 24);
        int panelWidth = Math.min(maxWidth, preferredWidth > 0 ? preferredWidth : compact ? 240 : 1104);
        int panelHeight = Math.min(maxHeight, preferredHeight > 0 ? preferredHeight : compact ? 200 : maxHeight);
        if (aspectWidth > 0 && width >= 620) {
            panelWidth = Math.min(panelWidth, panelHeight * aspectWidth / aspectHeight);
            panelHeight = Math.max(1, panelWidth * aspectHeight / aspectWidth);
        }
        if (preset == OreMenuLayouts.Preset.ANCHORED) {
            if (anchor == null) throw new IllegalStateException("anchored menus need a trigger rectangle");
            panel = OreMenuLayouts.anchoredBounds(anchor.get(), width, height, panelWidth, panelHeight);
        } else {
            panel = new ScreenRectangle((width - panelWidth) / 2, (height - panelHeight) / 2, panelWidth, panelHeight);
        }
        layout.setSize(panel.width(), panel.height());
        layout.setPosition(panel.left(), panel.top());
        int bodyX = bodySlot.getX();
        int bodyY = bodySlot.getY();
        int bodyWidth = Math.max(1, bodySlot.getWidth() - (preset == OreMenuLayouts.Preset.SPLIT ? 0 : 9));
        int bodyHeight = Math.max(1, bodySlot.getHeight());
        viewport = new ScreenRectangle(bodyX, bodyY, bodyWidth, bodyHeight);
        scrollbar.setPosition(bodyX + bodyWidth + 2, bodyY);
        scrollbar.setHeight(bodyHeight);
        reflow();
    }

    public void reflow() {
        if (!initialized) return;
        List<AbstractWidget> current = new ArrayList<>();
        activeBody.visitWidgets(current::add);
        current.forEach(this::applyUiFont);
        if (current.stream().anyMatch(chromeWidgets::contains)) {
            throw new IllegalArgumentException("body and fixed menu regions cannot share widgets");
        }
        boolean changed = !bodyWidgets.equals(current);
        if (changed) {
            bodyWidgets.forEach(this::removeWidget);
            bodyWidgets.clear();
            bodyWidgets.addAll(current);
            placeWidgetOrder();
        }
        if (preset == OreMenuLayouts.Preset.SPLIT && width < 620 && activeBody instanceof OreGrid stacked) {
            stacked.fitContent();
            stacked.setSize(viewport.width(), viewport.height());
            contentHeight = viewport.height();
        } else if (activeBody instanceof OreScrollPanel scrollPanel) {
            scrollPanel.setSize(viewport.width(), viewport.height());
            contentHeight = viewport.height();
        } else if (activeBody instanceof OreGrid grid) {
            grid.fitContent();
            grid.setWidth(viewport.width());
            contentHeight = grid.getContentHeight();
        } else if (activeBody instanceof OreResizableLayout resizable) {
            resizable.setSize(viewport.width(), viewport.height());
            contentHeight = viewport.height();
        }
        int maximum = Math.max(0, contentHeight - viewport.height());
        scrollOffset = Math.clamp(scrollOffset, 0, maximum);
        scrollbar.setMetrics(contentHeight, viewport.height(), scrollOffset);
        scrollbar.visible = maximum > 0;
        placeBody();
        revealFocused();
    }

    private void placeWidgetOrder() {
        chromeWidgets.forEach(this::removeWidget);
        bodyWidgets.forEach(this::removeWidget);
        removeWidget(scrollbar);
        layout.grid().visitChildren(child -> {
            if (child == bodySlot) bodyWidgets.forEach(this::addWidget);
            else child.visitWidgets(this::addWidget);
        });
        addWidget(scrollbar);
    }

    private void applyUiFont(AbstractWidget widget) {
        if (widget instanceof OreButton button) button.setFont(font());
        else if (widget instanceof OreToggle toggle) toggle.setFont(font());
        else if (widget instanceof OreValueButton button) button.setFont(font());
        else if (widget instanceof OreStatBar bar) bar.setFont(font());
        else if (widget instanceof OreAccordion accordion) accordion.setFont(font());
        else if (widget instanceof OreCard card) card.setFont(font());
        else if (widget instanceof OreSlider slider) slider.setFont(font());
        else if (widget instanceof OreLabel label) label.setFont(font());
        else if (widget instanceof OreTable table) table.setFont(font());
    }

    private void applyUiFont(LayoutElement element) {
        if (element instanceof OreNavBar navigation) navigation.setFont(font());
        if (element instanceof Layout layout) {
            layout.visitChildren(this::applyUiFont);
        }
    }

    private void placeBody() { activeBody.setPosition(viewport.left(), viewport.top() - scrollOffset); }

    private boolean accepts(GuiEventListener child, double x, double y) {
        if (!OreGrid.contains(panel, x, y)) return false;
        if (child == scrollbar) return scrollbar.visible;
        if (child instanceof AbstractWidget widget) {
            if (bodyWidgets.contains(widget)) {
                if (!OreGrid.contains(viewport, x, y)) return false;
                if (activeBody instanceof OreGrid grid) return grid.acceptsInput(widget, x, y);
                if (activeBody instanceof OreScrollPanel scrollPanel) return scrollPanel.acceptsInput(widget, x, y);
                return false;
            }
            if (chromeWidgets.contains(widget)) return layout.grid().acceptsInput(widget, x, y);
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (preset == OreMenuLayouts.Preset.ANCHORED && !OreGrid.contains(panel, mouseX, mouseY)) {
            onClose();
            return true;
        }
        List<? extends GuiEventListener> children = children();
        for (int index = children.size() - 1; index >= 0; index--) {
            GuiEventListener child = children.get(index);
            if (accepts(child, mouseX, mouseY) && child.mouseClicked(mouseX, mouseY, button)) {
                if (getFocused() != child) setFocused(child);
                setDragging(button == GLFW.GLFW_MOUSE_BUTTON_LEFT);
                pointerTarget = child;
                return true;
            }
        }
        pointerTarget = null;
        setDragging(false);
        setFocused(null);
        return OreGrid.contains(panel, mouseX, mouseY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        GuiEventListener target = pointerTarget;
        pointerTarget = null;
        setDragging(false);
        return target != null && target.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return pointerTarget != null && pointerTarget.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (super.mouseScrolled(mouseX, mouseY, horizontal, vertical)) return true;
        if (activeBody instanceof OreGrid grid && grid.scrollAt(mouseX, mouseY, vertical)) return true;
        if (activeBody instanceof OreScrollPanel panel && panel.scroll(mouseX, mouseY, vertical)) return true;
        if (preview instanceof OreScrollPanel panel && panel.scroll(mouseX, mouseY, vertical)) return true;
        if (!OreGrid.contains(viewport, mouseX, mouseY)) return false;
        scrollOffset = Math.clamp(scrollOffset - (int) Math.round(vertical * 24),
                0, Math.max(0, contentHeight - viewport.height()));
        scrollbar.setOffset(scrollOffset);
        placeBody();
        return true;
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        return super.getChildAt(mouseX, mouseY).filter(child -> accepts(child, mouseX, mouseY));
    }

    @Override
    public void setFocused(GuiEventListener listener) {
        super.setFocused(listener);
        revealFocused();
    }

    private void revealFocused() {
        if (!(getFocused() instanceof AbstractWidget widget) || !bodyWidgets.contains(widget)) return;
        if (widget.getY() < viewport.top()) scrollOffset -= viewport.top() - widget.getY();
        else if (widget.getBottom() > viewport.bottom()) scrollOffset += widget.getBottom() - viewport.bottom();
        scrollOffset = Math.clamp(scrollOffset, 0, Math.max(0, contentHeight - viewport.height()));
        scrollbar.setOffset(scrollOffset);
        placeBody();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (heldOpeningKeys.contains(keyCode)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (heldOpeningKeys.remove(keyCode)) return true;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (preset != OreMenuLayouts.Preset.ANCHORED) graphics.fill(0, 0, width, height, 0xB2000000);
        OreUiRenderer.window(graphics, panel.left(), panel.top(), panel.width(), panel.height(), 24);
    }

    private void renderMenu(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (layout == null) return;
        graphics.enableScissor(panel.left(), panel.top(), panel.right(), panel.bottom());
        try {
            layout.render(graphics, mouseX, mouseY, partialTick);
        } finally {
            graphics.disableScissor();
        }
        graphics.enableScissor(viewport.left(), viewport.top(), viewport.right(), viewport.bottom());
        try {
            int contentMouseY = OreGrid.contains(viewport, mouseX, mouseY) ? mouseY : Integer.MIN_VALUE;
            OreGrid.renderChild(activeBody, graphics, mouseX, contentMouseY, partialTick);
        } finally {
            graphics.disableScissor();
        }
        if (scrollbar.visible) scrollbar.render(graphics, mouseX, mouseY, partialTick);
        if (OreGrid.contains(viewport, mouseX, mouseY)) {
            for (AbstractWidget widget : bodyWidgets) {
                if (widget instanceof OreCard card && card.isHovered() && card.hoverDescription() != null) {
                    OreTooltip.draw(graphics, font(), List.of(card.hoverDescription()), mouseX, mouseY,
                            OreTooltip.Side.RIGHT, Math.min(260, Math.max(120, width - 16)));
                    break;
                }
            }
        }
    }

    @Override
    public void removed() {
        pointerTarget = null;
        setDragging(false);
        super.removed();
    }

    @Override
    public void onClose() {
        if (closeAction == null) super.onClose();
        else closeAction.run();
    }

    private static final class BodySlot extends AbstractWidget {
        private BodySlot() { super(0, 0, 1, 1, Component.empty()); }
        @Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}
        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
