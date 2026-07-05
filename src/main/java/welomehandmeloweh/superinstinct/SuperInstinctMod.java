package welomehandmeloweh.superinstinct;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(SuperInstinctMod.MOD_ID)
public final class SuperInstinctMod {
    public static final String MOD_ID = "superinstinct";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SuperInstinctMod() {
        LOGGER.info("Super Instinct standalone arrow tracer loaded");
    }
}
