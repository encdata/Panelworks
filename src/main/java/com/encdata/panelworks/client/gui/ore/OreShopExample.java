package com.encdata.panelworks.client.gui.ore;

import com.encdata.panelworks.client.gui.GuiTheme;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

final class OreShopExample {
    private record Offer(ItemStack stack, EquipmentSlot slot, int price, int stock) {}
    private static final int ITEM_GAP = 8;
    private static final int ITEM_MAX_SIZE = 180;
    private static final int MENU_WIDTH = 960;
    private static final int MENU_HEIGHT = 576;

    private static final class State {
        private int balance = 1250;
        private int selected = 0;
        private final int[] stocks = {8, 6, 4, 10};
        private boolean walking = true;
    }

    private static final List<Offer> OFFERS = List.of(
            new Offer(new ItemStack(Items.IRON_HELMET), EquipmentSlot.HEAD, 140, 8),
            new Offer(new ItemStack(Items.IRON_CHESTPLATE), EquipmentSlot.CHEST, 260, 6),
            new Offer(new ItemStack(Items.DIAMOND_PICKAXE), EquipmentSlot.MAINHAND, 500, 4),
            new Offer(new ItemStack(Items.SHIELD), EquipmentSlot.OFFHAND, 90, 10));

    private static KeyMapping openKey;

    private OreShopExample() {}

    static void registerKey(RegisterKeyMappingsEvent event) {
        if (FMLEnvironment.production) return;
        openKey = new KeyMapping("key.panelworks.shop_example", GLFW.GLFW_KEY_F8,
                "key.categories.panelworks");
        event.register(openKey);
    }

    static void tick() {
        if (FMLEnvironment.production) return;
        if (openKey != null && openKey.consumeClick()) open();
    }

    static void open() {
        if (FMLEnvironment.production) return;
        showHub();
    }

    private static OreGridScreen createScreen(Component title, OreMenuLayouts.Preset preset,
                                              Runnable closeAction, Consumer<OreGridScreen> build) {
        return new OreGridScreen(title, preset, build).closeAction(closeAction);
    }

    private static void showHub() {
        Minecraft minecraft = Minecraft.getInstance();
        OreGridScreen screen = createScreen(Component.translatable("oreui.examples.title"),
                OreMenuLayouts.Preset.SIMPLE, () -> minecraft.setScreen(null), OreShopExample::buildHub);
        minecraft.setScreen(screen);
    }

    private static void buildHub(OreGridScreen menu) {
        Minecraft minecraft = Minecraft.getInstance();
        configureMenu(menu);

        OreNavBar navigation = navigation(Component.translatable("oreui.examples.title"), menu::onClose);
        int columns = menu.width >= 650 ? 3 : menu.width >= 420 ? 2 : 1;
        int rows = (3 + columns - 1) / columns;
        OreGrid examples = new OreGrid(rows, columns).gaps(10, 10);
        for (int row = 0; row < rows; row++) examples.row(row, OreGrid.Track.flex(1, 120, 240));
        for (int column = 0; column < columns; column++) {
            examples.column(column, OreGrid.Track.flex(1, 120, 240));
        }
        examples.add(exampleCard("oreui.examples.gear_shop", "oreui.examples.gear_shop.description",
                OreIcons.BAG, () -> showGearShop()), 0, 0);
        examples.add(exampleCard("oreui.examples.controls", "oreui.examples.controls.description",
                OreIcons.SLIDERS, () -> showControlGallery()), 1 / columns, 1 % columns);
        examples.add(exampleCard("oreui.examples.object_lab", "oreui.examples.object_lab.description",
                OreIcons.GRID_LARGE, () -> showObjectLab()), 2 / columns, 2 % columns);

        menu.header(navigation);
        menu.body(examples);
        menu.footer(closeButton(menu::onClose));
    }

    private static OreCard exampleCard(String titleKey, String descriptionKey, OreIcons icon, Runnable action) {
        OreCard card = new OreCard(0, 0, 180, 110, Component.translatable(titleKey),
                Component.empty(), (graphics, bounds, mouseX, mouseY, partialTick) -> {
                    graphics.fill(bounds.left(), bounds.top(), bounds.right(), bounds.bottom(), OreUiRenderer.PANEL);
                    icon.draw(graphics, bounds.left() + (bounds.width() - 48) / 2,
                            bounds.top() + (bounds.height() - 48) / 2, 48, OreUiRenderer.TEXT);
                }, ignored -> action.run());
        card.setHoverDescription(Component.translatable(descriptionKey));
        card.setSelected(false);
        return card;
    }

    private static OreNavBar navigation(Component title, Runnable back) {
        OreNavBar navigation = new OreNavBar(title);
        OreButton backButton = navigation.addBackAction(Component.empty(), back);
        backButton.setIcon(OreIcons.CHEVRON_LEFT.texture(), true);
        OreButton closeButton = navigation.addStatusAction(Component.translatable("oreui.shop.close"),
                () -> Minecraft.getInstance().setScreen(null));
        closeButton.setStyle(OreButton.Style.RAISED);
        closeButton.setPalette(OreUiPalette.DESTRUCTIVE);
        closeButton.setIcon(OreIcons.CROSS.texture(), true);
        closeButton.setIconColor(0xFFFFFFFF);
        closeButton.setTooltip(Tooltip.create(Component.translatable("oreui.shop.close")));
        return navigation;
    }

    private static void configureMenu(OreGridScreen menu) {
        menu.size(MENU_WIDTH, MENU_HEIGHT).aspectRatio(5, 3);
        menu.options(OreMenuLayouts.Options.DEFAULT.padding(10).gap(8).headerHeight(28).footerHeight(34));
    }

    private static OreButton closeButton(Runnable action) {
        OreButton button = new OreButton(0, 0, 120, 24, Component.translatable("oreui.examples.close"),
                OreUiPalette.GENERAL, ignored -> action.run());
        return button;
    }

    private static OreButton backButton(Runnable action) {
        return new OreButton(0, 0, 120, 24, Component.translatable("gui.back"),
                OreUiPalette.GENERAL, ignored -> action.run());
    }

    private static void showGearShop() {
        Minecraft minecraft = Minecraft.getInstance();
        State state = new State();
        minecraft.setScreen(createScreen(Component.translatable("oreui.shop.title"),
                OreMenuLayouts.Preset.SPLIT, OreShopExample::showHub, menu -> build(menu, state)));
    }

    private static void build(OreGridScreen menu, State state) {
        Minecraft minecraft = Minecraft.getInstance();
        configureMenu(menu);
        int guiWidth = menu.width;
        boolean compact = guiWidth < 620;
        int fittedPanelWidth = Math.min(Math.max(1, menu.width - 24), 1020);
        int fittedPanelHeight = Math.min(Math.max(1, menu.height - 24), 612);
        if (guiWidth >= 620) fittedPanelWidth = Math.min(fittedPanelWidth, fittedPanelHeight * 5 / 3);
        int catalogWidth = compact
                ? fittedPanelWidth - 20 - 4 - 8
                : (fittedPanelWidth - 20 - 8) * 2 / 3 - 4 - 8;
        int catalogColumns = Math.clamp((catalogWidth + ITEM_GAP) / (ITEM_MAX_SIZE + ITEM_GAP),
                1, OFFERS.size());
        int catalogItemSize = Math.min(ITEM_MAX_SIZE,
                Math.max(100, (catalogWidth - ITEM_GAP * (catalogColumns - 1)) / catalogColumns));
        Map<EquipmentSlot, ItemStack> originalEquipment = new EnumMap<>(EquipmentSlot.class);
        OreNavBar navigation = navigation(Component.translatable("oreui.shop.title"), OreShopExample::showHub);

        OrePlayerPreview playerPreview = minecraft.player == null
                ? new OrePlayerPreview(0, 0, 224, 250, OrePlayerAppearance.defaultSkin())
                : new OrePlayerPreview(0, 0, 224, 250, () -> Minecraft.getInstance().player);
        playerPreview.setInteractive(false);
        playerPreview.setWalking(state.walking);
        playerPreview.setCrouching(false);
        playerPreview.setFollowMouse(true);
        if (minecraft.player != null) {
            playerPreview.copyEquipmentFromCurrentPlayer();
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.HAND || slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    originalEquipment.put(slot, minecraft.player.getItemBySlot(slot).copy());
                }
            }
        }
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND)) {
            originalEquipment.putIfAbsent(slot, ItemStack.EMPTY);
        }

        OreLabel selectedLabel = new OreLabel(0, 0, 220, 22,
                Component.translatable("oreui.shop.select"), OreUiRenderer.MUTED,
                OreLabel.Decoration.STATUS);
        OreToggle walking = new OreToggle(0, 0, 220, 24,
                Component.translatable("oreui.shop.walk"), OreToggle.Kind.SWITCH, state.walking, value -> {
                    state.walking = value;
                    playerPreview.setWalking(value);
                });
        OreButton resetView = new OreButton(0, 0, 220, 24,
                Component.translatable("oreui.shop.reset_view"), OreUiPalette.GENERAL,
                ignored -> playerPreview.resetView());
        resetView.setTextColor(0xFFFFFFFF);

        int catalogRows = (OFFERS.size() + catalogColumns - 1) / catalogColumns;
        OreGrid catalog = new OreGrid(catalogRows, catalogColumns).gaps(ITEM_GAP, ITEM_GAP);
        for (int column = 0; column < catalogColumns; column++) {
            catalog.column(column, OreGrid.Track.fixed(catalogItemSize));
        }
        for (int row = 0; row < catalogRows; row++) {
            catalog.row(row, OreGrid.Track.fixed(catalogItemSize));
        }
        OreButton[] buyButton = new OreButton[1];
        List<OreCard> cards = new ArrayList<>();
        for (int index = 0; index < OFFERS.size(); index++) {
            int offerIndex = index;
            Offer offer = OFFERS.get(index);
            OreCard card = new OreCard(0, 0, 140, 64, offer.stack().getHoverName(),
                    priceText(offer.price()), (graphics, bounds, mouseX, mouseY, partialTick) -> {
                        graphics.fill(bounds.left(), bounds.top(), bounds.right(), bounds.bottom(), OreUiRenderer.RECESSED);
                        float itemScale = Math.min(bounds.width(), bounds.height()) * 0.62F / 16.0F;
                        float itemX = bounds.left() + bounds.width() / 2.0F - 8.0F * itemScale;
                        float itemY = bounds.top() + bounds.height() / 2.0F - 8.0F * itemScale;
                        graphics.pose().pushPose();
                        graphics.pose().translate(itemX, itemY, 0);
                        graphics.pose().scale(itemScale, itemScale, 1);
                        graphics.renderItem(offer.stack(), 0, 0);
                        graphics.pose().popPose();
                    }, ignored -> {
                        state.selected = state.selected == offerIndex ? -1 : offerIndex;
                        for (int cardIndex = 0; cardIndex < cards.size(); cardIndex++) {
                            cards.get(cardIndex).setSelected(cardIndex == state.selected);
                        }
                        for (Map.Entry<EquipmentSlot, ItemStack> equipment : originalEquipment.entrySet()) {
                            playerPreview.setEquipment(equipment.getKey(), equipment.getValue());
                        }
                        if (state.selected < 0) {
                            selectedLabel.setText(Component.translatable("oreui.shop.select"));
                        } else {
                            Offer selectedOffer = OFFERS.get(state.selected);
                            selectedLabel.setText(Component.translatable("oreui.shop.previewing",
                                    selectedOffer.stack().getHoverName()));
                            showOffer(playerPreview, selectedOffer);
                        }
                        if (buyButton[0] != null) {
                            buyButton[0].active = state.selected >= 0 && state.stocks[state.selected] > 0
                                    && state.balance >= OFFERS.get(state.selected).price();
                        }
                    });
            card.setBadge(stockText(state.stocks[index]));
            card.setSelected(index == state.selected);
            cards.add(card);
            catalog.add(card, index / catalogColumns, index % catalogColumns);
        }
        if (state.selected >= 0) {
            selectedLabel.setText(Component.translatable("oreui.shop.previewing",
                    OFFERS.get(state.selected).stack().getHoverName()));
        }

        OreLabel previewHeading = new OreLabel(0, 0, 224, 20,
                Component.translatable("oreui.shop.player"), OreUiRenderer.TEXT, OreLabel.Decoration.TAG);
        OreGrid previewPanel = new OreGrid(5, 1).gaps(0, 6)
                .row(0, OreGrid.Track.fixed(20))
                .row(1, OreGrid.Track.fixed(250))
                .row(2, OreGrid.Track.fixed(24))
                .row(3, OreGrid.Track.fixed(24))
                .row(4, OreGrid.Track.fixed(24));
        previewPanel.add(previewHeading, 0, 0);
        previewPanel.add(playerPreview, 1, 0);
        previewPanel.add(selectedLabel, 2, 0);
        previewPanel.add(walking, 3, 0);
        previewPanel.add(resetView, 4, 0);
        OreScrollPanel catalogPanel = new OreScrollPanel(catalog);
        OreScrollPanel previewScrollPanel = new OreScrollPanel(previewPanel);

        OreLabel balanceLabel = new OreLabel(0, 0, 220, 24, balanceText(state.balance),
                OreUiRenderer.TEXT, OreLabel.Decoration.STATUS);
        OreButton buy = new OreButton(0, 0, 120, 24,
                Component.translatable("oreui.shop.buy"), OreUiPalette.COLORED, ignored -> {
                    if (state.selected < 0) return;
                    Offer offer = OFFERS.get(state.selected);
                    if (state.stocks[state.selected] <= 0 || state.balance < offer.price()) return;
                    state.balance -= offer.price();
                    state.stocks[state.selected]--;
                    balanceLabel.setText(balanceText(state.balance));
                    cards.get(state.selected).setBadge(stockText(state.stocks[state.selected]));
                    buyButton[0].active = state.stocks[state.selected] > 0
                            && state.balance >= offer.price();
                });
        buyButton[0] = buy;
        buy.active = state.selected >= 0 && state.stocks[state.selected] > 0
                && state.balance >= OFFERS.get(state.selected).price();
        OreGrid footer = new OreGrid(1, 2).gap(8)
                .column(0, OreGrid.Track.flex(1))
                .column(1, OreGrid.Track.flex(1, 88, 138));
        footer.add(balanceLabel, 0, 0);
        footer.add(buy, 0, 1);

        menu.header(navigation);
        menu.body(catalogPanel);
        menu.preview(previewScrollPanel);
        menu.footer((LayoutElement) footer);
        if (state.selected >= 0) showOffer(playerPreview, OFFERS.get(state.selected));
    }

    private static void showControlGallery() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(createScreen(Component.translatable("oreui.examples.controls"),
                OreMenuLayouts.Preset.SIMPLE, OreShopExample::showHub, OreShopExample::buildControlGallery));
    }

    private static void buildControlGallery(OreGridScreen menu) {
        configureMenu(menu);
        OreNavBar navigation = navigation(Component.translatable("oreui.examples.controls"),
                OreShopExample::showHub);
        double[] sliderState = {0.65};
        OreLabel accentValue = new OreLabel(0, 0, 220, 24,
                Component.literal(OreColorPicker.format(0xFF7345E5)), OreUiRenderer.TEXT,
                OreLabel.Decoration.STATUS);
        OreColorPicker color = new OreColorPicker(0, 0, 220, 28,
                Component.translatable("oreui.examples.controls.pick_color"), 0xFF7345E5,
                value -> {
                    accentValue.setText(Component.literal(OreColorPicker.format(value)));
                });
        List<Component> choices = List.of(Component.translatable("oreui.examples.controls.option.ore"),
                Component.translatable("oreui.examples.controls.option.brass"),
                Component.translatable("oreui.examples.controls.option.minecraft"));
        OreLabel choiceValue = new OreLabel(0, 0, 220, 24, choices.getFirst(), OreUiRenderer.TEXT,
                OreLabel.Decoration.STATUS);
        OreDropdown dropdown = new OreDropdown(0, 0, 220, 28, choices, 0,
                selected -> choiceValue.setText(choices.get(selected)));
        dropdown.setChoiceTextColor(1, GuiTheme.BRASS.text());
        OreToggle switchControl = new OreToggle(0, 0, 220, 28,
                Component.translatable("oreui.examples.controls.motion"), OreToggle.Kind.SWITCH, true,
                enabled -> {});
        OreToggle checkbox = new OreToggle(0, 0, 220, 28,
                Component.translatable("oreui.examples.controls.notifications"), OreToggle.Kind.CHECKBOX,
                false, enabled -> {});
        OreProgressIndicator progress = new OreProgressIndicator(0, 0, 220, 16,
                Component.translatable("oreui.examples.controls.progress"),
                OreProgressIndicator.Kind.BAR, () -> sliderState[0]);
        OreSlider slider = new OreSlider(0, 0, 220, 28,
                Component.translatable("oreui.examples.controls.scale"), 0.65, 20,
                value -> sliderState[0] = value);
        OreTextField textField = new OreTextField(Minecraft.getInstance().font, 0, 0, 220, 28,
                Component.translatable("oreui.examples.controls.text"));
        textField.setValue(Component.translatable("oreui.examples.controls.text_default").getString());

        List<LayoutElement> widgets = List.of(color, accentValue, dropdown, choiceValue,
                switchControl, checkbox, slider, progress, textField);
        List<Component> labels = List.of(Component.translatable("oreui.examples.controls.accent"),
                Component.translatable("oreui.examples.controls.accent_value"),
                Component.translatable("oreui.examples.controls.dropdown"),
                Component.translatable("oreui.examples.controls.selection"),
                Component.translatable("oreui.examples.controls.motion"),
                Component.translatable("oreui.examples.controls.notifications"),
                Component.translatable("oreui.examples.controls.scale"),
                Component.translatable("oreui.examples.controls.progress"),
                Component.translatable("oreui.examples.controls.text"));
        int columns = menu.width >= 650 ? 2 : 1;
        int rows = (widgets.size() + columns - 1) / columns;
        OreGrid controls = new OreGrid(rows, columns).gaps(12, 10);
        for (int row = 0; row < rows; row++) controls.row(row, OreGrid.Track.flex(1, 58, 94));
        for (int column = 0; column < columns; column++) controls.column(column, OreGrid.Track.flex(1, 200, 380));
        for (int index = 0; index < widgets.size(); index++) {
            controls.add(controlSection(labels.get(index), widgets.get(index)), index / columns, index % columns);
        }
        menu.header(navigation);
        menu.body(new OreScrollPanel(controls));
        menu.footer(backButton(menu::onClose));
    }

    private static OreGrid controlSection(Component title, LayoutElement widget) {
        OreGrid section = new OreGrid(2, 1).gap(4)
                .row(0, OreGrid.Track.fixed(20))
                .row(1, OreGrid.Track.flex(1, 24, 32))
                .column(0, OreGrid.Track.flex(1, 1, Integer.MAX_VALUE));
        section.add(new OreLabel(0, 0, 220, 20, title, OreUiRenderer.TEXT, OreLabel.Decoration.TAG), 0, 0);
        section.add(widget, 1, 0);
        return section;
    }

    private static void showObjectLab() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(createScreen(Component.translatable("oreui.examples.object_lab"),
                OreMenuLayouts.Preset.SIMPLE, OreShopExample::showHub, OreShopExample::buildObjectLab));
    }

    private static void buildObjectLab(OreGridScreen menu) {
        Minecraft minecraft = Minecraft.getInstance();
        configureMenu(menu);
        OreNavBar navigation = navigation(Component.translatable("oreui.examples.object_lab"),
                OreShopExample::showHub);
        int columns = menu.width >= 650 ? 3 : menu.width >= 420 ? 2 : 1;
        int rows = (3 + columns - 1) / columns;
        OreGrid objects = new OreGrid(rows * 2, columns).gaps(8, 8);
        for (int row = 0; row < rows; row++) {
            objects.row(row * 2, OreGrid.Track.fixed(24));
            objects.row(row * 2 + 1, OreGrid.Track.flex(1, 140, 300));
        }
        for (int column = 0; column < columns; column++) objects.column(column, OreGrid.Track.flex(1, 160, 320));

        OreItemPreview item = new OreItemPreview(0, 0, 220, 300, new ItemStack(Items.DIAMOND_PICKAXE));
        item.setInteractive(true);
        item.setFloating(true);
        OreBlockPreview block = new OreBlockPreview(0, 0, 220, 300, Blocks.FURNACE.defaultBlockState());
        block.setInteractive(true);
        OrePlayerPreview player = minecraft.player == null
                ? new OrePlayerPreview(0, 0, 220, 300, OrePlayerAppearance.defaultSkin())
                : new OrePlayerPreview(0, 0, 220, 300, () -> Minecraft.getInstance().player);
        player.setInteractive(false);
        player.setFollowMouse(true);
        for (OreModelPreview preview : List.of(item, block, player)) preview.setBackground(true);

        List<OreModelPreview> previews = List.of(item, block, player);
        List<Component> titles = List.of(Component.translatable("oreui.examples.object_lab.item"),
                Component.translatable("oreui.examples.object_lab.block"),
                Component.translatable("oreui.examples.object_lab.player"));
        for (int index = 0; index < previews.size(); index++) {
            int column = index % columns;
            int row = index / columns * 2;
            objects.add(new OreLabel(0, 0, 220, 20, titles.get(index),
                    OreUiRenderer.TEXT, OreLabel.Decoration.TAG), row, column);
            objects.add(previews.get(index), row + 1, column);
        }

        menu.header(navigation);
        menu.body(objects);
        menu.footer(backButton(menu::onClose));
    }

    private static void showOffer(OrePlayerPreview preview, Offer offer) {
        switch (offer.slot()) {
            case MAINHAND -> preview.setMainHand(offer.stack());
            case OFFHAND -> preview.setOffHand(offer.stack());
            default -> preview.setEquipment(offer.slot(), offer.stack());
        }
    }

    private static Component balanceText(int balance) {
        return Component.translatable("oreui.shop.balance", balance);
    }

    private static Component priceText(int price) {
        return Component.translatable("oreui.shop.price", price);
    }

    private static Component stockText(int stock) {
        return Component.translatable("oreui.shop.stock", stock);
    }

}
