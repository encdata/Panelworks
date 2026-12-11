package com.encdata.panelworks.client.gui.ore;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import com.mojang.authlib.GameProfile;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.encdata.panelworks.client.gui.ore.input.OreEntityRenderDispatcherAccessor;

public final class OrePlayerPreview extends OreModelPreview {
    private final Supplier<? extends LivingEntity> source;
    private final Map<EquipmentSlot, ItemStack> equipment = new EnumMap<>(EquipmentSlot.class);
    private final Map<EquipmentSlot, ItemStack> overrides = new EnumMap<>(EquipmentSlot.class);
    private OreCuriosSnapshot curios = OreCuriosSnapshot.EMPTY;
    private Player previewSource;
    private PreviewRemotePlayer preview;
    private ClientLevel previewLevel;
    private OrePlayerAppearance appearance;
    private final OreStandalonePlayerRenderer standaloneRenderer = new OreStandalonePlayerRenderer();
    private final List<Consumer<OrePlayerRenderContext>> standaloneLayers = new ArrayList<>();
    private BiConsumer<PlayerModel<?>, OrePlayerPose> poseModifier = (model, pose) -> {};
    private HumanoidArm mainArm = HumanoidArm.RIGHT;
    private boolean hasEquipmentSnapshot;
    private boolean explicitEquipmentSnapshot;
    private float standaloneZoom = 1;
    private float scale;
    private boolean standaloneWalking;
    private boolean standaloneCrouching;
    private boolean standaloneFollowMouse;
    private HumanoidArm standaloneSwingArm = HumanoidArm.RIGHT;
    private double standaloneSwingStart = -1;
    private int standaloneSwingCooldown;
    private boolean walking;
    private boolean crouching;
    private boolean swingLoop;
    private boolean useItemLoop;
    private int swingCooldown;
    private InteractionHand swingHand = InteractionHand.MAIN_HAND;
    private InteractionHand usingHand;
    private boolean pendingSwing;
    private double mouseX;
    private double mouseY;
    private boolean renderingStandaloneLayers;

    public OrePlayerPreview(int x, int y, int width, int height, Supplier<? extends LivingEntity> source) {
        super(x, y, width, height, Component.translatable("gui.player"),
                (graphics, bounds, yaw, pitch, roll, mouseX, mouseY, partial) -> {});
        this.source = Objects.requireNonNull(source);
        scale = Math.max(16, Math.min(width, height)) * 0.42F;
        setRotation(0, 0, 0);
        setModelRenderer(this::renderPreview);
    }

    public OrePlayerPreview(int x, int y, int width, int height, OrePlayerAppearance appearance) {
        this(x, y, width, height, () -> null);
        setAppearance(appearance);
    }

    public void setAppearance(OrePlayerAppearance appearance) {
        this.appearance = Objects.requireNonNull(appearance);
    }

    private void renderStandaloneLayers(GuiGraphics graphics, OrePlayerRenderContext context) {
        if (standaloneLayers.isEmpty()) return;
        renderingStandaloneLayers = true;
        try {
            for (Consumer<OrePlayerRenderContext> layer : standaloneLayers) {
                graphics.pose().pushPose();
                try { layer.accept(context); }
                finally { graphics.pose().popPose(); }
            }
        } finally {
            renderingStandaloneLayers = false;
        }
    }

    public void setStandalonePoseModifier(BiConsumer<PlayerModel<?>, OrePlayerPose> modifier) {
        poseModifier = Objects.requireNonNull(modifier);
    }

    public void setStandaloneModelFactory(OrePlayerModelFactory factory) {
        standaloneRenderer.setFactory(Objects.requireNonNull(factory));
    }

    public void addStandaloneLayer(Consumer<OrePlayerRenderContext> layer) {
        if (renderingStandaloneLayers) throw new IllegalStateException("cannot change preview layers while rendering");
        standaloneLayers.add(Objects.requireNonNull(layer));
    }

    public boolean removeStandaloneLayer(Consumer<OrePlayerRenderContext> layer) {
        if (renderingStandaloneLayers) throw new IllegalStateException("cannot change preview layers while rendering");
        return standaloneLayers.remove(layer);
    }

    public void setStandaloneWalking(boolean walking) { standaloneWalking = walking; }
    public void setStandaloneCrouching(boolean crouching) { standaloneCrouching = crouching; }
    public void setStandaloneFollowMouse(boolean follow) { standaloneFollowMouse = follow; }
    public void playStandaloneSwing(HumanoidArm arm) {
        standaloneSwingArm = Objects.requireNonNull(arm);
        standaloneSwingStart = animationSeconds();
        standaloneSwingCooldown = 12;
    }

    public void playSwing(InteractionHand hand) {
        swingHand = Objects.requireNonNull(hand);
        pendingSwing = true;
        stopUsingItem();
        if (appearance != null) {
            HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
            playStandaloneSwing(arm);
            pendingSwing = false;
        } else if (preview != null) {
            startSwing();
        }
    }

    public void setSwingLoop(boolean loop) { swingLoop = loop; }
    public void setWalking(boolean walking) {
        this.walking = walking;
        standaloneWalking = walking;
    }
    public void setCrouching(boolean crouching) {
        this.crouching = crouching;
        standaloneCrouching = crouching;
        if (preview != null) preview.setCrouching(crouching);
    }
    public void setFollowMouse(boolean follow) { standaloneFollowMouse = follow; }
    public void playUseItem(InteractionHand hand) {
        usingHand = Objects.requireNonNull(hand);
        pendingSwing = false;
        if (preview != null) preview.beginUse(hand);
    }
    public void setUseItemLoop(boolean loop) { useItemLoop = loop; }
    public void stopUsingItem() {
        usingHand = null;
        if (preview != null) preview.endUse();
    }

    private void startSwing() {
        if (preview == null) return;
        preview.animateSwing(swingHand);
        pendingSwing = false;
        swingCooldown = 12;
    }

    @Override
    protected void onAnimationTicks(int ticks, float partialTick) {
        for (int tick = 0; tick < ticks; tick++) {
            if (standaloneSwingCooldown > 0) standaloneSwingCooldown--;
            if (appearance != null) {
                if (swingLoop && standaloneSwingCooldown == 0) {
                    HumanoidArm arm = swingHand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
                    playStandaloneSwing(arm);
                }
                continue;
            }
            if (preview == null) continue;
            if (swingCooldown > 0) swingCooldown--;
            if (swingLoop && swingCooldown == 0 && usingHand == null) startSwing();
            preview.tickPreview(walking);
            if (usingHand != null && !preview.isUsingItem()) {
                if (useItemLoop) preview.beginUse(usingHand);
                else usingHand = null;
            }
        }
    }

    private OrePlayerPose standalonePose() {
        float lookYaw = standaloneFollowMouse
                ? Math.clamp((float) (getX() + width / 2.0 - mouseX) * 0.5F, -35, 35) : 0;
        float lookPitch = standaloneFollowMouse
                ? Math.clamp((float) (mouseY - getY() - height / 2.0) * 0.5F, -25, 25) : 0;
        float swing = standaloneSwingStart < 0 ? 0
                : Math.clamp((float) ((animationSeconds() - standaloneSwingStart) / 0.35), 0, 1);
        return new OrePlayerPose(animationSeconds(), standaloneWalking, standaloneCrouching,
                lookYaw, lookPitch, standaloneSwingArm, swing);
    }

    public OrePlayerAppearance getAppearance() { return appearance; }
    public boolean isStandalone() { return appearance != null; }
    public void useEntityRendering() { appearance = null; }

    public boolean copyEquipmentFromCurrentPlayer() {
        return copyEquipmentFrom(Minecraft.getInstance().player);
    }

    public boolean copyEquipmentFrom(Player player) {
        if (player == null) return false;
        stopUsingItem();
        pendingSwing = false;
        overrides.clear();
        captureEquipment(player);
        explicitEquipmentSnapshot = true;
        preview = null;
        return true;
    }

    public boolean isCuriosSnapshotAvailable() { return curios.available(); }
    public int getCopiedCuriosCount() { return curios.equippedCount(); }
    public int getCopiedCosmeticCuriosCount() { return curios.cosmeticCount(); }

    private void captureEquipment(Player player) {
        equipment.clear();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HAND || slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                equipment.put(slot, player.getItemBySlot(slot).copy());
            }
        }
        overrides.forEach((slot, stack) -> equipment.put(slot, stack.copy()));
        mainArm = player.getMainArm();
        curios = captureCurios(player);
        hasEquipmentSnapshot = true;
    }

    private static OreCuriosSnapshot captureCurios(Player player) {
        if (!ModList.get().isLoaded("curios")) return OreCuriosSnapshot.EMPTY;
        try {
            Class<?> bridge = Class.forName(OrePlayerPreview.class.getPackageName() + ".OreCuriosSupport", true,
                    OrePlayerPreview.class.getClassLoader());
            return (OreCuriosSnapshot) bridge.getDeclaredMethod("capture", LivingEntity.class).invoke(null, player);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("could not capture optional curios equipment", exception);
        }
    }

    public void setMainHand(ItemStack stack) { setSlot(EquipmentSlot.MAINHAND, stack); }
    public void setOffHand(ItemStack stack) { setSlot(EquipmentSlot.OFFHAND, stack); }
    public void setEquipment(EquipmentSlot slot, ItemStack stack) { setSlot(slot, stack); }

    private void setSlot(EquipmentSlot slot, ItemStack stack) {
        EquipmentSlot target = Objects.requireNonNull(slot);
        ItemStack copy = Objects.requireNonNull(stack).copy();
        overrides.put(target, copy);
        equipment.put(target, copy.copy());
        preview = null;
    }

    @Override
    protected float pixelsPerModelUnit() { return appearance == null ? scale / 32.0F : standaloneZoom * height / 32.0F; }

    @Override
    protected boolean hasModel() {
        return appearance != null || source.get() instanceof Player player && player.level() instanceof ClientLevel;
    }

    @Override
    protected Component emptyMessage() { return Component.translatable("oreui.preview.player.unavailable"); }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        this.mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth()
                / Math.max(1, minecraft.getWindow().getScreenWidth());
        this.mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight()
                / Math.max(1, minecraft.getWindow().getScreenHeight());
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
    }

    private void renderPreview(GuiGraphics graphics, ScreenRectangle bounds, float yaw, float pitch, float roll,
                               int mouseX, int mouseY, float partialTick) {
        if (appearance != null) {
            standaloneRenderer.render(graphics, bounds, appearance, yaw, pitch, roll, standaloneZoom,
                    standalonePose(), poseModifier, context -> renderStandaloneLayers(graphics, context));
            return;
        }
        LivingEntity current = source.get();
        if (!(current instanceof Player player) || !(player.level() instanceof ClientLevel level)) return;
        if (!hasEquipmentSnapshot || (!explicitEquipmentSnapshot && previewSource != player)) captureEquipment(player);
        if (preview == null || previewLevel != level || previewSource != player) createPreview(player, level);
        renderEntity(graphics, yaw, pitch, roll, (int) this.mouseX, (int) this.mouseY);
    }

    private void renderEntity(GuiGraphics graphics, float yaw, float pitch, float roll, int mouseX, int mouseY) {
        ScreenRectangle bounds = renderBounds();
        float fit = Math.max(1, Math.min(bounds.width() * 0.75F, bounds.height() * 0.75F)
                / preview.getBbHeight()) * zoom();
        float centerX = bounds.left() + bounds.width() / 2.0F;
        float centerY = bounds.top() + bounds.height() / 2.0F;
        float lookYaw = standaloneFollowMouse
                ? Math.clamp((centerX - mouseX) * 0.5F, -35, 35) : 0;
        float lookPitch = standaloneFollowMouse
                ? Math.clamp((mouseY - centerY) * 0.5F, -25, 25) : 0;
        float oldBodyYaw = preview.yBodyRot;
        float oldYaw = preview.getYRot();
        float oldPitch = preview.getXRot();
        float oldHeadYaw = preview.yHeadRot;
        float oldOldHeadYaw = preview.yHeadRotO;
        float bodyYaw = 180.0F + yaw;
        preview.yBodyRot = bodyYaw;
        preview.setYRot(bodyYaw);
        preview.setXRot(-pitch + lookPitch);
        preview.yHeadRot = preview.yHeadRotO = bodyYaw + lookYaw;
        Quaternionf orientation = new Quaternionf().rotateZ((float) Math.PI);
        if (roll != 0) orientation.rotateZ(roll * (float) Math.PI / 180.0F);
        Quaternionf camera = new Quaternionf();
        EntityRenderDispatcher renderer = Minecraft.getInstance().getEntityRenderDispatcher();
        try {
            try (OreEntityPreviewRenderScope ignored = new OreEntityPreviewRenderScope(
                    (OreEntityRenderDispatcherAccessor) renderer, camera)) {
                InventoryScreen.renderEntityInInventory(graphics, centerX, centerY, fit,
                        new Vector3f(0, preview.getBbHeight() / 2.0F, 0), orientation, camera, preview);
            }
        } finally {
            preview.yBodyRot = oldBodyYaw;
            preview.setYRot(oldYaw);
            preview.setXRot(oldPitch);
            preview.yHeadRot = oldHeadYaw;
            preview.yHeadRotO = oldOldHeadYaw;
        }
    }

    private void createPreview(Player player, ClientLevel level) {
        previewLevel = level;
        previewSource = player;
        PlayerSkin skin = player instanceof AbstractClientPlayer clientPlayer ? clientPlayer.getSkin() : null;
        GameProfile profile = new GameProfile(UUID.randomUUID(), player.getGameProfile().getName());
        preview = new PreviewRemotePlayer(level, profile, skin);
        preview.setMainArm(mainArm);
        preview.setPos(player.getX(), player.getY(), player.getZ());
        preview.setYRot(player.getYRot());
        preview.setXRot(player.getXRot());
        preview.setPose(player.getPose());
        preview.setShiftKeyDown(player.isCrouching());
        preview.setYRot(0);
        preview.yRotO = 0;
        preview.yBodyRot = preview.yBodyRotO = 0;
        preview.yHeadRot = preview.yHeadRotO = 0;
        preview.setXRot(0);
        preview.xRotO = 0;
        preview.setCrouching(crouching);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HAND || slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                ItemStack stack = equipment.get(slot);
                preview.setItemSlot(slot, stack == null ? ItemStack.EMPTY : stack.copy());
            }
        }
        curios.installer().accept(preview);
        if (usingHand != null) preview.beginUse(usingHand);
        if (pendingSwing) startSwing();
    }

    private static final class PreviewRemotePlayer extends RemotePlayer {
        private final PlayerSkin skin;
        private int useItemRemaining;

        private PreviewRemotePlayer(ClientLevel level, GameProfile profile, PlayerSkin skin) {
            super(level, profile);
            this.skin = skin;
        }

        @Override
        public PlayerSkin getSkin() {
            return skin == null ? super.getSkin() : skin;
        }

        private void setCrouching(boolean crouching) {
            setShiftKeyDown(crouching);
            setPose(crouching ? Pose.CROUCHING : Pose.STANDING);
        }

        private void animateSwing(InteractionHand hand) {
            endUse();
            swingTime = -1;
            swinging = true;
            swingingArm = hand;
        }

        private void beginUse(InteractionHand hand) {
            endUse();
            ItemStack item = getItemInHand(hand);
            int duration = item.isEmpty() ? 0 : item.getUseDuration(this);
            if (duration <= 0) return;
            swinging = false;
            attackAnim = oAttackAnim = 0;
            setLivingEntityFlag(2, hand == InteractionHand.OFF_HAND);
            setLivingEntityFlag(1, true);
            useItem = item;
            useItemRemaining = duration;
        }

        private void endUse() {
            setLivingEntityFlag(1, false);
            setLivingEntityFlag(2, false);
            useItem = ItemStack.EMPTY;
            useItemRemaining = 0;
        }

        private void tickPreview(boolean walking) {
            tickCount++;
            oAttackAnim = attackAnim;
            xRotO = getXRot();
            yRotO = getYRot();
            yBodyRotO = yBodyRot;
            yHeadRotO = yHeadRot;
            updateSwingTime();
            walkAnimation.update(walking ? 0.6F : 0, 0.4F);
            if (isUsingItem() && --useItemRemaining <= 0) endUse();
        }
    }
}
