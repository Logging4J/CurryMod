package dev.logging4j.currymod.module.modules.client;

import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.screen.hud.HudEditorScreen;
import lombok.Getter;

@Getter
@Module.Info(name = "HudEditor", description = "Hud Editor", category = Module.Category.CLIENT)
public class HudEditor extends Module {

    private final OptionBoolean descriptionPerson = new OptionBoolean("Description Person", true);

    public HudEditor() {
        addOptions(descriptionPerson);
    }

    @Override
    protected void onEnable() {
        if (nullCheck()) {
            setEnabled(false);
            return;
        }

        mc.setScreen(HudEditorScreen.getInstance());
    }
}
