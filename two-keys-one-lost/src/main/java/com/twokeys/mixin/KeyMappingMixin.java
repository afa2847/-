package com.twokeys.mixin;

import com.twokeys.TwoKeysClient;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Минимальное вмешательство: отключённое действие просто никогда не «нажато». */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {

    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void twokeys$isDown(CallbackInfoReturnable<Boolean> cir) {
        if (TwoKeysClient.isDisabled(((KeyMapping) (Object) this).getName())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true)
    private void twokeys$consumeClick(CallbackInfoReturnable<Boolean> cir) {
        if (TwoKeysClient.isDisabled(((KeyMapping) (Object) this).getName())) {
            cir.setReturnValue(false);
        }
    }
}
