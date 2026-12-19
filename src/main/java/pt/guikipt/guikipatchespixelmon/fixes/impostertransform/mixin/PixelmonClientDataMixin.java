package pt.guikipt.guikipatchespixelmon.fixes.impostertransform.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.pokemon.species.Stats;
import com.pixelmonmod.pixelmon.client.gui.battles.PixelmonClientData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import pt.guikipt.guikipatchespixelmon.fixes.impostertransform.BaseStatsFallback;

@Mixin(value = PixelmonClientData.class, remap = false)
public abstract class PixelmonClientDataMixin {
    @Shadow(remap = false)
    public Species species;

    @Shadow(remap = false)
    public String form;

    // getBaseStats() feeds toPokemonBase(), getTypes() and the battle overlays, none of which
    // check for null. A transformed Ditto can arrive with a form its species doesn't have.
    @ModifyReturnValue(
            method = "getBaseStats()Lcom/pixelmonmod/pixelmon/api/pokemon/species/Stats;",
            at = @At("RETURN"),
            require = 1,
            allow = 1,
            remap = false
    )
    private Stats guiki$fallBackToDefaultForm(Stats original) {
        return original != null ? original : BaseStatsFallback.resolve(this.species, this.form);
    }
}
