package pt.guikipt.guikipatchespixelmon.fixes.raidevolution.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.pixelmonmod.pixelmon.battles.raids.data.RaidData;
import com.pixelmonmod.pixelmon.battles.raids.data.update.RaidIntent;
import com.pixelmonmod.pixelmon.entities.DenEntity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pt.guikipt.guikipatchespixelmon.fixes.raidevolution.RaidStartValidation;
import pt.guikipt.guikipatchespixelmon.fixes.raidevolution.RaidAttemptLog;

@Mixin(value = RaidData.class, remap = false)
public abstract class RaidDataMixin {
    @Unique
    private RaidAttemptLog.Actor guiki$startInitiator;

    @WrapMethod(method = "processIntent", require = 1, allow = 1, remap = false)
    private void guiki$trackInitiator(RaidIntent intent, ServerPlayer sender, Operation<Void> original) {
        RaidAttemptLog.Actor previous = RaidAttemptLog.enterIntent(sender);
        try {
            original.call(intent, sender);
        } finally {
            RaidAttemptLog.leaveIntent(previous);
        }
    }

    // Reject before the 100-tick countdown begins. During the countdown Pixelmon re-sends
    // OpenRaidPacket every second, which replaces any screen the client has open, including
    // the move-replacement BattleScreen opened by the evolution. That screen owns the camera
    // and does not restore the view when replaced, leaving the client on a removed camera.
    @Inject(
            method = "start()V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1,
            allow = 1,
            remap = false
    )
    private void guiki$validateRaidCountdown(CallbackInfo ci) {
        RaidData raid = (RaidData) (Object) this;

        if (!RaidStartValidation.isPartyReady(raid)) {
            RaidAttemptLog.blockedStart(raid, RaidAttemptLog.Stage.COUNTDOWN, RaidAttemptLog.currentInitiator());
            RaidStartValidation.notifyPartyNotReady(raid);
            ci.cancel();
        } else {
            this.guiki$startInitiator = RaidAttemptLog.currentInitiator();
        }
    }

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

        // Fallback for an evolution that begins during the countdown.
        if (!RaidStartValidation.isPartyReady(raid)) {
            RaidAttemptLog.blockedStart(raid, RaidAttemptLog.Stage.BATTLE_START, this.guiki$startInitiator);
            raid.abort();
            ci.cancel();
        }
    }
}
