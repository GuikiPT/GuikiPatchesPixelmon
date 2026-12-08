package pt.guikipt.guikipatchespixelmon.fixes.raidevolution;

import com.mojang.logging.LogUtils;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.storage.PartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.battles.raids.data.RaidData;
import com.pixelmonmod.pixelmon.entities.DenEntity;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Local audit records for blocked actions; they do not establish a player's intent. */
public final class RaidAttemptLog {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int COOLDOWN_TICKS = 20;
    // Both the intent context and rate limit are used only on the logical server thread.
    private static final ThreadLocal<Actor> INITIATOR = new ThreadLocal<>();
    private static final Map<ServerPlayer, EnumMap<Stage, Integer>> LAST_LOGGED = new WeakHashMap<>();

    private RaidAttemptLog() {}

    public enum Stage { ENTRY, COUNTDOWN, BATTLE_START }

    public record Actor(String name, UUID uuid) {}

    public static Actor enterIntent(ServerPlayer player) {
        Actor previous = INITIATOR.get();
        INITIATOR.set(new Actor(player.getGameProfile().getName(), player.getUUID()));
        return previous;
    }

    public static void leaveIntent(Actor previous) {
        if (previous == null) {
            INITIATOR.remove();
        } else {
            INITIATOR.set(previous);
        }
    }

    public static Actor currentInitiator() {
        return INITIATOR.get();
    }

    public static void blockedEntry(ServerPlayer player, DenEntity den, PartyStorage party) {
        try {
            if (!shouldLog(player, Stage.ENTRY)) {
                return;
            }
            LOGGER.warn("[GuikiPatchesPixelmon] [RaidEvolutionBug] {} (UUID: {}) tried to open a {} raid. Entry was blocked because their party contains a Pokémon that is still evolving. Dimension: {}. Den position: {}. Den entity ID: {}. Evolving Pokémon: {}. The raid screen was not opened.",
                    player.getGameProfile().getName(), player.getUUID(),
                    den.getRaidType().unwrapKey().map(key -> key.location().toString()).orElse("unknown"),
                    den.level().dimension().location(), den.blockPosition().toShortString(), den.getId(), evolvingPokemon(party));
        } catch (RuntimeException | LinkageError error) {
            LOGGER.warn("[GuikiPatchesPixelmon] [RaidEvolutionBug] A raid entry was blocked, but its details could not be recorded.", error);
        }
    }

    public static void blockedStart(RaidData raid, Stage stage, Actor initiator) {
        try {
            ServerPlayer actor = initiator == null ? null
                    : raid.getLevel().getServer().getPlayerList().getPlayer(initiator.uuid());
            if (actor != null && !shouldLog(actor, stage)) {
                return;
            }

            List<String> participants = new ArrayList<>();
            List<String> reasons = new ArrayList<>();
            for (RaidData.RaidPlayer participant : raid.getPlayers()) {
                if (!participant.isPlayer()) {
                    continue;
                }
                ServerPlayer player = participant.playerEntity;
                PartyStorage party = StorageProxy.getPartyNow(player);
                List<String> evolving = party == null ? List.of() : evolvingPokemon(party);
                String reason = party == null ? "party details unavailable"
                        : evolving.isEmpty() ? "no Pokémon evolving" : "evolving Pokémon: " + evolving;
                if (party == null) {
                    reasons.add(player.getGameProfile().getName() + "'s party details are unavailable");
                } else if (!evolving.isEmpty()) {
                    reasons.add(player.getGameProfile().getName() + " has Pokémon that are still evolving: " + evolving);
                }
                Pokemon selected = party == null ? null : party.get(participant.uuid);
                participants.add(player.getGameProfile().getName() + " (UUID: " + player.getUUID()
                        + "): selected Pokémon: " + describePokemon(selected)
                        + "; selected Pokémon UUID: " + participant.uuid + "; " + reason);
            }

            String position = raid.getDenEntity(raid.getLevel())
                    .map(den -> den.blockPosition().toShortString()).orElse("unknown");
            String action = stage == Stage.COUNTDOWN ? "start the countdown for" : "begin the battle in";
            LOGGER.warn("[GuikiPatchesPixelmon] [RaidEvolutionBug] {} (UUID: {}) tried to {} the {} raid. The start was blocked: {}. Dimension: {}. Den position: {}. Den entity ID: {}. Stars: {}. Raid boss: {}. Participants: {}.",
                    initiator == null ? "Unknown player" : initiator.name(),
                    initiator == null ? "unknown" : initiator.uuid(),
                    action,
                    raid.getType().unwrapKey().map(key -> key.location().toString()).orElse("unknown"),
                    reasons,
                    raid.getLevel().dimension().location(), position, raid.getDen(), raid.getStars(),
                    describePokemon(raid.getPokemon()), participants);
        } catch (RuntimeException | LinkageError error) {
            LOGGER.warn("[GuikiPatchesPixelmon] [RaidEvolutionBug] A raid start was blocked at {}, but its details could not be recorded.", stage, error);
        }
    }

    private static boolean shouldLog(ServerPlayer player, Stage stage) {
        EnumMap<Stage, Integer> times = LAST_LOGGED.computeIfAbsent(player, ignored -> new EnumMap<>(Stage.class));
        int now = player.server.getTickCount();
        Integer previous = times.get(stage);
        if (previous != null && now - previous < COOLDOWN_TICKS) {
            return false;
        }
        times.put(stage, now);
        return true;
    }

    private static List<String> evolvingPokemon(PartyStorage party) {
        List<String> result = new ArrayList<>();
        for (Pokemon pokemon : party.getAll()) {
            if (pokemon != null && pokemon.getPixelmonEntity().map(entity -> entity.isEvolving()).orElse(false)) {
                result.add(describePokemon(pokemon));
            }
        }
        return result;
    }

    private static String describePokemon(Pokemon pokemon) {
        if (pokemon == null) {
            return "unavailable";
        }
        return pokemon.getSpecies().getName() + " (level " + pokemon.getPokemonLevel()
                + ", form: " + pokemon.getFormName() + ", UUID: " + pokemon.getUUID() + ")";
    }
}
