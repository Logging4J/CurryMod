package dev.logging4j.currymod.hud;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.hud.elements.*;
import dev.logging4j.currymod.listener.IRender2DListener;
import dev.logging4j.currymod.screen.hud.HudEditorScreen;
import dev.logging4j.currymod.util.MinecraftInterface;
import lombok.Getter;
import org.joml.Matrix3x2fStack;

import java.util.List;

public class HudManager implements IRender2DListener, MinecraftInterface {

    @Getter
    private final List<HudElement> hudElements = List.of(
            new WatermarkElement(),
            new ModuleListElement(),
            new LocationElement(),
            new WelcomerElement(),
            new TextRadarElement(),
            new FPSElement()
    );

    public HudManager() {
        DietrichEvents2.global().subscribe(Render2DEvent.ID, this);
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (mc.currentScreen instanceof HudEditorScreen || mc.getDebugHud().shouldShowDebugHud()) return;

        Matrix3x2fStack matrices = event.getContext().getMatrices();
        for (HudElement hudElement : hudElements) {
            hudElement.clampHudElement();
            if (!hudElement.isShown()) continue;

            matrices.pushMatrix();
            matrices.scale(hudElement.scale, hudElement.scale);
            hudElement.render(event.getContext());
            matrices.popMatrix();
        }
    }
}
