package pt.guikipt.guikipatchespixelmon.fixes.impostertransform;

import com.mojang.logging.LogUtils;
import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.pokemon.species.Stats;
import org.slf4j.Logger;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pixelmon's battle overlay looks up a Pokémon's stats from the species and form name it was sent.
 * When a Ditto with Imposter transforms at battle start, the opponent's client can receive a form
 * name that doesn't exist on that species, so the lookup returns null and the battle screen crashes.
 */
public final class BaseStatsFallback {
    private static final Logger LOGGER = LogUtils.getLogger();
    // Each unknown species and form pair is logged once per session.
    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private BaseStatsFallback() {}

    public static Stats resolve(Species species, String form) {
        if (species == null) {
            return null;
        }

        Stats fallback = species.getDefaultForm();
        if (fallback == null) {
            fallback = species.getFirstForm();
        }

        if (LOGGED.add(species.getName() + ':' + form)) {
            LOGGER.warn("[GuikiPatchesPixelmon] [ImposterTransformCrash] {} has no form named '{}'. Using '{}' instead so the battle screen doesn't crash.",
                    species.getName(), form, fallback == null ? "none" : fallback.getName());
        }
        return fallback;
    }
}
