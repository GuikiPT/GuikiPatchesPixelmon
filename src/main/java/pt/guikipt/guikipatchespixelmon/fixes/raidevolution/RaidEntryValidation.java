package pt.guikipt.guikipatchespixelmon.fixes.raidevolution;

import com.pixelmonmod.pixelmon.api.events.raids.DenEvent;
import com.pixelmonmod.pixelmon.api.storage.PartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import net.minecraft.server.level.ServerPlayer;

/**
 * Keeps players out of a raid while a Pokémon in their party is evolving.
 *
 * <p>While the raid screen is open, the evolution's move-replacement BattleScreen can replace it.
 * The raid screen then sends a quit, the server answers with CloseRaidPacket, and
 * TeraRaidStartScreen.close() closes whatever screen is open, including that BattleScreen.
 * BattleScreen does not restore the view when closed that way, leaving the client on a removed
 * camera. Not opening the raid screen at all avoids every variant of this.
 */
public final class RaidEntryValidation {

    private RaidEntryValidation() {}

    public static void onDenInteract(DenEvent.Interact event) {
        if (!event.wasRightClick() || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        PartyStorage party = StorageProxy.getPartyNow(player);
        if (party != null && RaidStartValidation.hasEvolvingPokemon(party)) {
            event.setCanceled(true);
            RaidAttemptLog.blockedEntry(player, event.getDen(), party);
            RefusalMessages.send(player, "You cannot join a raid while a Pokémon is evolving.");
        }
    }
}
