package dev.logging4j.currymod.module.modules.visual;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IGameJoinListener;
import dev.logging4j.currymod.listener.IPrePlayerTickListener;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Module.Info(name = "Freecam", description = "Detaches the camera from the player while leaving the player in place.", category = Module.Category.VISUAL)
public class Freecam extends Module implements IPrePlayerTickListener, IGameJoinListener {

    private static final double STOP_EPSILON = 1.0E-4;

    private final OptionNumber<Double> speed = new OptionNumber<>("Speed", 0.5D, 0.1D, 3.0D, 0.1D);
    private final OptionBoolean smooth = new OptionBoolean("Smooth", true);
    private final OptionNumber<Double> acceleration = new OptionNumber<>("Acceleration", 0.35D, 0.05D, 1.0D, 0.05D);
    private final OptionNumber<Double> friction = new OptionNumber<>("Friction", 0.2D, 0.02D, 1.0D, 0.02D);

    private Perspective previousPerspective;
    private Vec3d position, previousPosition;
    private Vec3d velocity = Vec3d.ZERO;
    private float yaw, previousYaw;
    private float pitch, previousPitch;

    public Freecam() {
        addOptions(speed, smooth, acceleration, friction);
    }

    @Override
    protected void onEnable() {
        if (nullCheck()) {
            setEnabled(false);
            return;
        }

        previousPerspective = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.FIRST_PERSON);

        position = previousPosition = mc.gameRenderer.getCamera().getCameraPos();
        velocity = Vec3d.ZERO;
        yaw = previousYaw = mc.player.getYaw();
        pitch = previousPitch = mc.player.getPitch();

        DietrichEvents2.global().subscribe(PrePlayerTickEvent.ID, this);
        DietrichEvents2.global().subscribe(GameJoinEvent.ID, this);
    }

    @Override
    protected void onDisable() {
        DietrichEvents2.global().unsubscribe(PrePlayerTickEvent.ID, this);
        DietrichEvents2.global().unsubscribe(GameJoinEvent.ID, this);

        if (previousPerspective != null) {
            mc.options.setPerspective(previousPerspective);
        }

        previousPerspective = null;
        position = previousPosition = null;
        velocity = Vec3d.ZERO;
    }

    @Override
    public void onPrePlayerTick() {
        double forward = axis(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
        double strafe = axis(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
        double vertical = axis(mc.options.jumpKey.isPressed(), mc.options.sneakKey.isPressed());

        double yawRadians = Math.toRadians(yaw);
        Vec3d wish = new Vec3d(
                strafe * Math.cos(yawRadians) - forward * Math.sin(yawRadians),
                vertical,
                forward * Math.cos(yawRadians) + strafe * Math.sin(yawRadians)
        );
        if (wish.lengthSquared() > 0.0) {
            wish = wish.normalize();
        }

        double maxSpeed = speed.getValue();
        if (smooth.getValue()) {
            velocity = applyFriction(velocity);
            velocity = accelerate(velocity, wish, maxSpeed);
        } else {
            velocity = wish.multiply(maxSpeed);
        }

        previousPosition = position;
        previousYaw = yaw;
        previousPitch = pitch;
        position = position.add(velocity);
    }

    @Override
    public void onGameJoin(GameJoinEvent event) {
        setEnabled(false);
    }

    private Vec3d applyFriction(Vec3d current) {
        double length = current.length();
        if (length < STOP_EPSILON) return Vec3d.ZERO;

        double drop = Math.max(length, speed.getValue() * 0.25) * friction.getValue();
        return current.multiply(Math.max(0.0, length - drop) / length);
    }

    private Vec3d accelerate(Vec3d current, Vec3d wish, double maxSpeed) {
        if (wish.lengthSquared() == 0.0) return current;

        double addSpeed = maxSpeed - current.dotProduct(wish);
        if (addSpeed <= 0.0) return current;

        double accel = Math.min(acceleration.getValue() * maxSpeed, addSpeed);
        return current.add(wish.multiply(accel));
    }

    public boolean isActive() {
        return isEnabled() && position != null;
    }

    public void turnCamera(double yawDelta, double pitchDelta) {
        previousYaw = yaw;
        previousPitch = pitch;
        yaw += (float) yawDelta * 0.15F;
        pitch = MathHelper.clamp(pitch + (float) pitchDelta * 0.15F, -90.0F, 90.0F);
    }

    public Vec3d getCameraPosition(float tickDelta) {
        return new Vec3d(
                MathHelper.lerp(tickDelta, previousPosition.x, position.x),
                MathHelper.lerp(tickDelta, previousPosition.y, position.y),
                MathHelper.lerp(tickDelta, previousPosition.z, position.z)
        );
    }

    public float getCameraYaw(float tickDelta) {
        return MathHelper.lerp(tickDelta, previousYaw, yaw);
    }

    public float getCameraPitch(float tickDelta) {
        return MathHelper.lerp(tickDelta, previousPitch, pitch);
    }

    private static int axis(boolean positive, boolean negative) {
        return positive == negative ? 0 : (positive ? 1 : -1);
    }
}
