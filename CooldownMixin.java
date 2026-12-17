package pl.cooldown.mixin;

import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.cooldown.CooldownMod;

@Mixin(ItemCooldownManager.class)
public class CooldownMixin {
    @Inject(method = "set(Lnet/minecraft/util/Identifier;I)V", at = @At("HEAD"))
    private void cooldownhud$set(Identifier group, int ticks, CallbackInfo ci) {
        CooldownMod.onCooldown(this, group, ticks);
    }

    @Inject(method = "remove(Lnet/minecraft/util/Identifier;)V", at = @At("HEAD"))
    private void cooldownhud$remove(Identifier group, CallbackInfo ci) {
        CooldownMod.onCooldown(this, group, 0);
    }
}
