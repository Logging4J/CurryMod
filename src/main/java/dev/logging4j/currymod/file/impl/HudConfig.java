package dev.logging4j.currymod.file.impl;

import com.google.gson.JsonObject;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.file.Config;
import dev.logging4j.currymod.hud.HudElement;

import java.io.File;

public class HudConfig extends Config {

    private final File dir = new File(CurryMod.FOLDER, "hud");

    @Override
    public void write() {
        for (HudElement hudElement : CurryMod.getHudManager().getHudElements()) {
            JsonObject json = new JsonObject();
            json.addProperty("shown", hudElement.isShown());
            json.addProperty("scale", hudElement.scale);
            json.addProperty("x", hudElement.x);
            json.addProperty("y", hudElement.y);
            writeJson(file(hudElement), json);
        }
    }

    @Override
    public void read() {
        for (HudElement hudElement : CurryMod.getHudManager().getHudElements()) {
            JsonObject json = readJson(file(hudElement));
            if (json == null) continue;

            try {
                if (json.has("shown")) hudElement.setShown(json.get("shown").getAsBoolean());
                if (json.has("scale")) hudElement.scale = json.get("scale").getAsFloat();
                if (json.has("x")) hudElement.x = json.get("x").getAsInt();
                if (json.has("y")) hudElement.y = json.get("y").getAsInt();
            } catch (RuntimeException e) {
                CurryMod.LOGGER.error("HUD config [{}] is malformed", hudElement.getName(), e);
            }
        }
    }

    private File file(HudElement hudElement) {
        return new File(dir, hudElement.getName() + ".json");
    }
}
