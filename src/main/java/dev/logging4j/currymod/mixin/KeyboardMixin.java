package dev.logging4j.currymod.mixin;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IKeyListener;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {

    @Inject(
            method = "onKey",
            at = @At("HEAD")
    )
    public void onKeyHEAD(long window, int action, KeyInput input, CallbackInfo ci) {
        IKeyListener.KeyEvent event = new IKeyListener.KeyEvent(input.key(), action);
        DietrichEvents2.global().call(IKeyListener.KeyEvent.ID, event);
    }
}
