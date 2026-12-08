package pt.guikipt.guikipatchespixelmon;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(GuikiPatchesPixelmon.MOD_ID)
public final class GuikiPatchesPixelmon {
    public static final String MOD_ID = "guikipatchespixelmon";
    private static final Logger LOGGER = LogUtils.getLogger();

    public GuikiPatchesPixelmon() {
        LOGGER.info("GuikiPatchesPixelmon loaded");
    }
}
