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

            if (hasEvolvingPokemon(party)) {
                return false;
            }
        }

        return true;
    }

    public static boolean hasEvolvingPokemon(PartyStorage party) {
        return party.findOne(pokemon ->
                pokemon.getPixelmonEntity()
                        .map(entity -> entity.isEvolving())
                        .orElse(false)
        ) != null;
    }

    public static void notifyPartyNotReady(RaidData raid) {
        for (RaidData.RaidPlayer participant : raid.getPlayers()) {
            if (participant.isPlayer() && participant.playerEntity != null) {
                RefusalMessages.send(participant.playerEntity, "The raid cannot start while a Pokémon is evolving.");
            }
        }
    }
}
