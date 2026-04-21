package me.hiresh.schizophreniacraft.mixin.client;

import me.hiresh.schizophreniacraft.client.effects.ControlLoss;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(at = @At("HEAD"), method = "tick", cancellable = true)
    private void onTick(CallbackInfo ci){
        if(ControlLoss.isActive()) {
            ControlLoss.applyInputOverride((Input) (Object) this);
            ci.cancel();
        }
    }
}
