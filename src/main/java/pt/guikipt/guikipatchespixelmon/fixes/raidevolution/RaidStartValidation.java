package pt.guikipt.guikipatchespixelmon.fixes.raidevolution;

import com.pixelmonmod.pixelmon.api.storage.PartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.battles.raids.data.RaidData;

public final class RaidStartValidation {

    private RaidStartValidation() {}

    public static boolean isPartyReady(RaidData raid) {
        for (RaidData.RaidPlayer participant : raid.getPlayers()) {
            if (!participant.isPlayer()) {
                continue;
            }

            PartyStorage party = StorageProxy.getPartyNow(participant.playerEntity);
            if (party == null) {
                return false;
            }

            boolean evolving = party.findOne(pokemon ->
                    pokemon.getPixelmonEntity()
                            .map(entity -> entity.isEvolving())
                            .orElse(false)
            ) != null;

            if (evolving) {
                return false;
            }
        }

        return true;
    }
}
