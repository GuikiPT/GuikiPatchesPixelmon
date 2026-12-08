package pt.guikipt.guikipatchespixelmon;

import com.mojang.logging.LogUtils;
import com.pixelmonmod.pixelmon.Pixelmon;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import pt.guikipt.guikipatchespixelmon.fixes.raidevolution.RaidEntryValidation;

@Mod(GuikiPatchesPixelmon.MOD_ID)
public final class GuikiPatchesPixelmon {
    public static final String MOD_ID = "guikipatchespixelmon";
    private static final Logger LOGGER = LogUtils.getLogger();

    public GuikiPatchesPixelmon() {
        // Pixelmon events use their own bus; Pixelmon is loaded first (ordering="AFTER").
        Pixelmon.EVENT_BUS.addListener(RaidEntryValidation::onDenInteract);
        LOGGER.info("GuikiPatchesPixelmon loaded");
    }
}
