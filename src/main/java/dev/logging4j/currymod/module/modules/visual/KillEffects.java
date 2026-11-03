package dev.logging4j.currymod.module.modules.visual;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.listener.IPacketReceiveListener;
import dev.logging4j.currymod.listener.IRender2DListener;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionMode;
import dev.logging4j.currymod.util.ResourceBank;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Module.Info(name = "KillEffects", description = "Kill effects", category = Module.Category.VISUAL)
public class KillEffects extends Module implements IPacketReceiveListener, IRender2DListener {

    private static final int PHONK_SOUND_COUNT = 10;
    private static final int SKULL_TEXTURE_SIZE = 512;
    private static final long SKULL_DURATION_MS = 3000L;

    private final OptionMode mode = new OptionMode("Mode", "PhonkEdit", "Lightning", "PhonkEdit");

    private final List<SoundEvent> phonkSounds = new ArrayList<>();
    private final List<Identifier> skulls = new ArrayList<>();

    private Identifier currentSkull;
    private long skullEndTime;

    public KillEffects() {
        addOptions(mode);

        for (int i = 1; i <= PHONK_SOUND_COUNT; i++) {
            Identifier id = ResourceBank.of("phonk/" + i);
            phonkSounds.add(Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id)));
        }

        mc.execute(() -> {
            skulls.clear();
            mc.getResourceManager().findResources(
                    "textures/skulls",
                    id -> id.getNamespace().equals(CurryMod.MOD_ID) && id.getPath().endsWith(".png")
            ).keySet().stream().sorted(Comparator.comparing(Identifier::toString)).forEach(skulls::add);
        });
    }

    @Override
    protected void onEnable() {
        DietrichEvents2.global().subscribe(PacketReceiveEvent.ID, this);
        DietrichEvents2.global().subscribe(Render2DEvent.ID, this);
    }

    @Override
    protected void onDisable() {
        DietrichEvents2.global().unsubscribe(PacketReceiveEvent.ID, this);
        DietrichEvents2.global().unsubscribe(Render2DEvent.ID, this);
        currentSkull = null;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (nullCheck()) return;
        if (!(event.getPacket() instanceof EntityStatusS2CPacket packet) || packet.getStatus() != EntityStatuses.PLAY_DEATH_SOUND_OR_ADD_PROJECTILE_HIT_PARTICLES) return;
        if (!(packet.getEntity(mc.world) instanceof PlayerEntity player)) return;

        switch (mode.getValue()) {
            case "Lightning" -> {
                LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
                lightning.updatePositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
                mc.world.addEntity(lightning);
            }
            case "PhonkEdit" -> {
                mc.player.playSound(phonkSounds.get(mc.world.random.nextInt(phonkSounds.size())), 1.0f, 1.0f);

                if (!skulls.isEmpty()) {
                    currentSkull = skulls.get(mc.world.random.nextInt(skulls.size()));
                    skullEndTime = System.currentTimeMillis() + SKULL_DURATION_MS;
                }
            }
        }
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (currentSkull == null) return;

        if (System.currentTimeMillis() >= skullEndTime) {
            currentSkull = null;
            return;
        }

        DrawContext context = event.getContext();
        int screenW = context.getScaledWindowWidth();
        int screenH = context.getScaledWindowHeight();

        float scale = (float) (Math.min((double) screenW / SKULL_TEXTURE_SIZE, (double) screenH / SKULL_TEXTURE_SIZE) * 0.3);
        float size = SKULL_TEXTURE_SIZE * scale;

        float offsetX = screenW / 2f - size / 2f;
        float offsetY = screenH / 2f - size / 2f + screenH * 0.25f;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(offsetX, offsetY);
        context.getMatrices().scale(scale, scale);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, currentSkull, 0, 0, 0, 0, SKULL_TEXTURE_SIZE, SKULL_TEXTURE_SIZE, SKULL_TEXTURE_SIZE, SKULL_TEXTURE_SIZE);
        context.getMatrices().popMatrix();
    }

    @Override
    public String getDisplayInfo() {
        return mode.getValue();
    }
}
