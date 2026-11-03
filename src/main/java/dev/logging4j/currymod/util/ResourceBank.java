package dev.logging4j.currymod.util;

import dev.logging4j.currymod.CurryMod;
import lombok.experimental.UtilityClass;
import net.minecraft.util.Identifier;

@UtilityClass
public class ResourceBank {

    public final Identifier AVERI = of("textures/imhere.png");
    public final Identifier TITLE = of("textures/gui/title.png");

    public Identifier of(String path) {
        return Identifier.of(CurryMod.MOD_ID, path);
    }
}
