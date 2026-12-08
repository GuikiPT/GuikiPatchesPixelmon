package pt.guikipt.guikipatchespixelmon.fixes.raidevolution.mixin;

import com.pixelmonmod.pixelmon.battles.raids.data.RaidData;
import com.pixelmonmod.pixelmon.entities.DenEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pt.guikipt.guikipatchespixelmon.fixes.raidevolution.RaidStartValidation;

@Mixin(value = RaidData.class, remap = false)
public abstract class RaidDataMixin {

    @Inject(
            method = "startRaid(Lcom/pixelmonmod/pixelmon/entities/DenEntity;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1,
            allow = 1,
            remap = false
    )
    private void guiki$validateRaidStart(DenEntity den, CallbackInfo ci) {
        RaidData raid = (RaidData) (Object) this;

        if (!RaidStartValidation.isPartyReady(raid)) {
            raid.abort();
            ci.cancel();
        }
    }
}
