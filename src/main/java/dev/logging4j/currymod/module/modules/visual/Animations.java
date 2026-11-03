package dev.logging4j.currymod.module.modules.visual;

import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.module.option.options.OptionMode;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;

@Module.Info(name = "Animations", description = "1.8 style sword block animations", category = Module.Category.VISUAL)
public class Animations extends Module {

    private final OptionMode mode = new OptionMode("Mode", "1.7",
            "1.7", "Old", "Plain", "Exhibition", "Swank", "Push", "Sigma",
            "Astolfo", "Point", "Front", "Dash", "Edit", "Wingy", "Down", "Down 2", "Spin", "Spinny");
    private final OptionNumber<Double> spinSpeed = new OptionNumber<>("Spin Speed", 2.0, 0.0, 10.0, 0.5);
    private final OptionNumber<Double> offsetX = new OptionNumber<>("X", 0.0, -1.0, 1.0, 0.01);
    private final OptionNumber<Double> offsetY = new OptionNumber<>("Y", 0.0, -1.0, 1.0, 0.01);
    private final OptionNumber<Double> offsetZ = new OptionNumber<>("Z", 0.0, -1.0, 1.0, 0.01);
    private final OptionBoolean noHitDip = new OptionBoolean("No Hit Dip", true);

    private static final float OLD_SCALE = 0.4f;

    public Animations() {
        addOptions(mode, spinSpeed, offsetX, offsetY, offsetZ, noHitDip);
    }

    public boolean shouldAnimate(AbstractClientPlayerEntity player, Hand hand, ItemStack stack) {
        return isEnabled()
                && hand == Hand.MAIN_HAND
                && stack.isIn(ItemTags.SWORDS)
                && mc.options.useKey.isPressed()
                && mc.currentScreen == null
                && !player.isUsingItem();
    }

    public boolean shouldRemoveHitDip() {
        return isEnabled() && noHitDip.getValue();
    }

    public void apply(MatrixStack matrices, Arm arm, float equip, float swing) {
        float side = arm == Arm.RIGHT ? 1f : -1f;
        float swingSin = MathHelper.sin(MathHelper.sqrt(swing) * MathHelper.PI);
        float swingSquareSin = MathHelper.sin(swing * swing * MathHelper.PI);

        rawTranslate(matrices, side, offsetX.getValue().floatValue(), offsetY.getValue().floatValue(), offsetZ.getValue().floatValue());

        switch (mode.getValue()) {
            case "1.7" -> {
                transformFirstPersonItem(matrices, side, equip, swing);
                blockTransform(matrices, side);
            }
            case "Old" -> {
                rawTranslate(matrices, side, 0.08f, -0.027f, -0.33f);
                transformFirstPersonItem(matrices, side, equip, swing);
                blockTransform(matrices, side);
            }
            case "Plain" -> {
                rawTranslate(matrices, side, 0f, 0.1f, 0f);
                transformFirstPersonItem(matrices, side, equip, 0f);
                blockTransform(matrices, side);
            }
            case "Exhibition" -> {
                transformFirstPersonItem(matrices, side, equip / 2f, 0f);
                translate(matrices, side, 0f, 0.3f, 0f);
                rotate(matrices, side, -swingSin * 31f, 1f, 0f, 2f);
                rotate(matrices, side, -swingSin * 33f, 1.5f, swingSin / 1.1f, 0f);
                blockTransform(matrices, side);
            }
            case "Swank" -> {
                transformFirstPersonItem(matrices, side, equip / 2f, swing);
                rotate(matrices, side, swingSin * 15f, -swingSin, 0f, 9f);
                rotate(matrices, side, swingSin * 40f, 1f, -swingSin / 2f, 0f);
                blockTransform(matrices, side);
            }
            case "Push" -> {
                transformFirstPersonItem(matrices, side, equip, 0f);
                rotate(matrices, side, -swingSin * 20f, swingSin / 2f, 1f, 4f);
                rotate(matrices, side, -swingSin * 30f, 1f, swingSin / 3f, 0f);
                blockTransform(matrices, side);
            }
            case "Sigma" -> {
                transformFirstPersonItem(matrices, side, equip / 2f, 0f);
                rotate(matrices, side, -swingSin * 27.5f, -8f, 0f, 9f);
                rotate(matrices, side, -swingSin * 45f, 1f, swingSin / 2f, 0f);
                blockTransform(matrices, side);
            }
            case "Astolfo" -> {
                float swingSinAlt = MathHelper.sin(MathHelper.sqrt(swing) * 3.1f);
                transformFirstPersonItem(matrices, side, equip, swing, -1f, -45f);
                rotate(matrices, side, -swingSin * 25f, -8f, -0.2f, 9f);
                rotate(matrices, side, -swingSinAlt * 30f, 1f, swingSinAlt / 2f, 0f);
                blockTransform(matrices, side);
            }
            case "Point" -> {
                transformFirstPersonItem(matrices, side, equip / 4f, 0f);
                rotate(matrices, side, -swingSin * 20f, swingSin / 2f, 0f, 9f);
                rotate(matrices, side, -swingSin * 30f, 1f, swingSin / 2f, 0f);
                blockTransform(matrices, side);
            }
            case "Front" -> {
                transformFirstPersonItem(matrices, side, equip / 2f, 0f);
                rotate(matrices, side, -swingSquareSin * 20f, swingSquareSin / 2f, 0f, 9f);
                rotate(matrices, side, -swingSquareSin * 30f, 1f, swingSquareSin / 2f, 0f);
                blockTransform(matrices, side);
            }
            case "Dash" -> {
                transformFirstPersonItem(matrices, side, equip / 2f, 0f);
                rotate(matrices, side, -swingSin * 30f, 9f, -0.2f, 9f);
                rotate(matrices, side, -swingSin * 22.5f, swingSin, 0f, 9f);
                rotate(matrices, side, -swingSin * 30f, swingSin, swingSin / 2f, 0f);
                blockTransform(matrices, side);
            }
            case "Edit" -> {
                transformFirstPersonItem(matrices, side, equip / 2f, swing);
                rotate(matrices, side, swingSin * 30f, -swingSin, 0f, 9f);
                rotate(matrices, side, swingSin * 40f, 1f, -swingSin, 0f);
                blockTransform(matrices, side);
            }
            case "Wingy" -> {
                rawTranslate(matrices, side, 0.1f, 0.09f, 0.1f);
                rotate(matrices, side, -swingSin * 25f, -8f, -0.2f, 9f);
                transformFirstPersonItem(matrices, side, equip, swing);
                blockTransform(matrices, side);
            }
            case "Down" -> {
                rawTranslate(matrices, side, 0f, 0.15f, 0f);
                transformFirstPersonItem(matrices, side, 0.1f, 0f);
                blockTransform(matrices, side);
                translate(matrices, side, -0.1f, 0.2f, 0f);
                rotate(matrices, side, -swingSin * 40f, -8f, 0f, 9f);
                rotate(matrices, side, -swingSin * 80f, 1f, -0.4f, 0f);
            }
            case "Down 2" -> {
                transformFirstPersonItem(matrices, side, equip, 0f);
                blockTransform(matrices, side);
                rotate(matrices, side, -swingSin * 35f, -8f, 0f, 9f);
                rotate(matrices, side, -swingSin * 70f, 1.5f, -0.4f, 0f);
            }
            case "Spin" -> {
                rotate(matrices, side, spinAngle(), 0f, 1f, 5f);
                transformFirstPersonItem(matrices, side, equip, 0f);
                blockTransform(matrices, side);
            }
            case "Spinny" -> {
                transformFirstPersonItem(matrices, side, equip, 0f);
                translate(matrices, side, 0.5f, 0.1f, 0f);
                rotate(matrices, side, 10f, -2f, 1f, 0f);
                rotate(matrices, side, spinAngle(), 0f, 1f, 0f);
            }
        }

        toModernModelSpace(matrices, side);
    }

    private float spinAngle() {
        double seconds = System.nanoTime() / 1.0E9;
        return (float) ((seconds * spinSpeed.getValue() * 60.0) % 360.0);
    }

    private static void transformFirstPersonItem(MatrixStack matrices, float side, float equip, float swing) {
        transformFirstPersonItem(matrices, side, equip, swing, -20f, -80f);
    }

    private static void transformFirstPersonItem(MatrixStack matrices, float side, float equip, float swing, float rollDegrees, float pitchDegrees) {
        matrices.translate(side * 0.56f, -0.52f + equip * -0.6f, -0.72f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 45f));

        float f = MathHelper.sin(swing * swing * MathHelper.PI);
        float f1 = MathHelper.sin(MathHelper.sqrt(swing) * MathHelper.PI);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * f * -20f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * f1 * rollDegrees));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f1 * pitchDegrees));
    }

    private static void blockTransform(MatrixStack matrices, float side) {
        translate(matrices, side, -0.5f, 0.2f, 0f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 30f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80f));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 60f));
    }

    private static void toModernModelSpace(MatrixStack matrices, float side) {
        matrices.translate(0f, -0.1f, -0.05f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45f));
    }

    private static void rawTranslate(MatrixStack matrices, float side, float x, float y, float z) {
        matrices.translate(side * x, y, z);
    }

    private static void translate(MatrixStack matrices, float side, float x, float y, float z) {
        matrices.translate(side * x * OLD_SCALE, y * OLD_SCALE, z * OLD_SCALE);
    }

    private static void rotate(MatrixStack matrices, float side, float degrees, float x, float y, float z) {
        y *= side;
        z *= side;
        float length = MathHelper.sqrt(x * x + y * y + z * z);
        if (length < 1.0E-6f || degrees == 0f) return;

        matrices.multiply(new Quaternionf().rotationAxis(degrees * MathHelper.RADIANS_PER_DEGREE, x / length, y / length, z / length));
    }

    @Override
    public String getDisplayInfo() {
        return mode.getValue();
    }
}
