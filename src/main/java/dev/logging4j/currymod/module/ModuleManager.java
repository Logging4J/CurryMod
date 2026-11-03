package dev.logging4j.currymod.module;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IKeyListener;
import dev.logging4j.currymod.module.modules.client.ClickGUI;
import dev.logging4j.currymod.module.modules.client.Colors;
import dev.logging4j.currymod.module.modules.client.DiscordRPC;
import dev.logging4j.currymod.module.modules.client.HudEditor;
import dev.logging4j.currymod.module.modules.exploit.XCarry;
import dev.logging4j.currymod.module.modules.fun.Twerk;
import dev.logging4j.currymod.module.modules.misc.AutoRespawn;
import dev.logging4j.currymod.module.modules.misc.ChatModifier;
import dev.logging4j.currymod.module.modules.misc.PlayerProtect;
import dev.logging4j.currymod.module.modules.movement.AutoWalk;
import dev.logging4j.currymod.module.modules.movement.EntityControl;
import dev.logging4j.currymod.module.modules.movement.Sprint;
import dev.logging4j.currymod.module.modules.movement.Velocity;
import dev.logging4j.currymod.module.modules.visual.*;
import dev.logging4j.currymod.util.MinecraftInterface;
import lombok.Getter;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class ModuleManager implements IKeyListener, MinecraftInterface {

    @Getter
    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> moduleMap = new HashMap<>();

    public ModuleManager() {
        add(new Colors());
        add(new DiscordRPC());
        add(new HudEditor());
        add(new ClickGUI());
        add(new AutoWalk());
        add(new EntityControl());
        add(new Sprint());
        add(new Velocity());
        add(new Animations());
        add(new Brightness());
        add(new Freecam());
        add(new KillEffects());
        add(new NoRender());
        add(new SkyColor());
        add(new SwingSpeed());
        add(new Time());
        add(new ViewClip());
        add(new AutoRespawn());
        add(new ChatModifier());
        add(new PlayerProtect());
        add(new XCarry());
        add(new Twerk());

        modules.sort(Comparator.comparing(Module::getName));

        DietrichEvents2.global().subscribe(KeyEvent.ID, this);
    }

    private void add(Module module) {
        modules.add(module);
        moduleMap.put(module.getClass(), module);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> moduleClass) {
        return (T) moduleMap.get(moduleClass);
    }

    public Module getModule(String name) {
        return modules.stream()
                .filter(module -> module.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public List<Module> getEnabledModules() {
        return modules.stream().filter(Module::isEnabled).toList();
    }

    public List<Module> getModulesInCategory(Module.Category category) {
        return modules.stream().filter(module -> module.getCategory() == category).toList();
    }

    @Override
    public void onKey(KeyEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || event.getKey() == GLFW.GLFW_KEY_UNKNOWN || mc.currentScreen != null) return;

        for (Module module : modules) {
            if (module.getKeybind().getValue().getCode() == event.getKey()) {
                module.toggle();
            }
        }
    }
}
