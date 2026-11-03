package dev.logging4j.currymod.module.modules.movement;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IPrePlayerTickListener;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionMode;
import net.minecraft.entity.Entity;

@Module.Info(name = "Sprint", description = "Automatically sprint", category = Module.Category.MOVEMENT)
public class Sprint extends Module implements IPrePlayerTickListener {

    private final OptionMode mode = new OptionMode("Mode", "Rage", "Legit", "Rage");

    public Sprint() {
        addOptions(mode);
    }

    @Override
    protected void onEnable() {
        DietrichEvents2.global().subscribe(PrePlayerTickEvent.ID, this);
    }

    @Override
    protected void onDisable() {
        DietrichEvents2.global().unsubscribe(PrePlayerTickEvent.ID, this);
    }

    @Override
    public void onPrePlayerTick() {
        mc.player.setSprinting(canSprint());
    }

    public boolean canSprint() {
        if (isRage()) return true;

        float threshold = mc.player.isSubmergedInWater() ? 1.0E-5F : 0.8F;
        if (mc.player.forwardSpeed <= threshold) return false;

        Entity vehicle = mc.player.getVehicle();
        boolean canSprint = vehicle != null
                ? vehicle.canSprintAsVehicle() && vehicle.isLogicalSideForUpdatingMovement()
                : mc.player.getHungerManager().canSprint();

        return canSprint
                && !mc.player.isPartlyTouchingWater()
                && !mc.player.hasBlindnessEffect()
                && (!mc.player.horizontalCollision || mc.player.collidedSoftly);
    }

    private boolean isRage() {
        return mode.getValue().equals("Rage");
    }

    @Override
    public String getDisplayInfo() {
        return mode.getValue();
    }
}
