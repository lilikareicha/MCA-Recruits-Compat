package com.example.mcarecruits.mixin.client;

import com.example.mcarecruits.client.ClientLooks;
import net.conczin.mca.client.gui.VillagerEditorScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

/**
 * On a recruit, MCA's editor only shows the appearance pages: no personality, traits or debug
 * page. (The server ignores those values for recruits as well.)
 */
@Mixin(VillagerEditorScreen.class)
public class VillagerEditorScreenMixin {
    private static final Set<String> mcarecruits$HIDDEN_PAGES = Set.of("personality", "traits", "debug");

    @Shadow
    @Final
    UUID villagerUUID;

    @Inject(method = "getPages", at = @At("RETURN"), cancellable = true)
    private void mcarecruits$appearanceOnly(CallbackInfoReturnable<String[]> cir) {
        if (villagerUUID != null && ClientLooks.hasLook(villagerUUID)) {
            cir.setReturnValue(Arrays.stream(cir.getReturnValue())
                    .filter(page -> !mcarecruits$HIDDEN_PAGES.contains(page))
                    .toArray(String[]::new));
        }
    }
}
