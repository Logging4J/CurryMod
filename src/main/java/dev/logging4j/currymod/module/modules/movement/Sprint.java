package dev.logging4j.currymod.module.modules.movement;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IPrePlayerTickListener;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionMode;

@Module.Info(name = "Sprint", description = "Lazy ass nigger cant hit cntrl", category = Module.Category.MOVEMENT)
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
        float movement = mode.getValue().equalsIgnoreCase("Rage") ? (Math.abs(mc.player.forwardSpeed) + Math.abs(mc.player.sidewaysSpeed)) : mc.player.forwardSpeed;

        if (movement <= (mc.player.isSubmergedInWater() ? 1.0E-5F : 0.8)) {
            if (mode.getValue().equalsIgnoreCase("Legit")) return false;
        }

        boolean strictSprint = !(mc.player.isPartlyTouchingWater())
                && !mc.player.hasBlindnessEffect()
                && mc.player.hasVehicle() ? (mc.player.getVehicle().canSprintAsVehicle() && mc.player.getVehicle().isLogicalSideForUpdatingMovement()) : mc.player.getHungerManager().canSprint()
                && (!mc.player.horizontalCollision || mc.player.collidedSoftly);

        return mode.getValue().equalsIgnoreCase("Rage") || strictSprint;
    }

    @Override
    public String getDisplayInfo() {
        return mode.getValue();
    }
}
