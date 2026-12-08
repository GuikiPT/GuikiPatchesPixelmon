package pt.guikipt.guikipatchespixelmon.fixes.raidevolution;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.WeakHashMap;

/** Sends raid refusal messages at most once per second per player. */
final class RefusalMessages {
    private static final int COOLDOWN_TICKS = 20;
    // Accessed on the logical server thread only. Weak keys: a relogged or respawned
    // player is a new ServerPlayer, and the old entry is dropped by the garbage collector.
    private static final Map<ServerPlayer, Integer> LAST_SENT = new WeakHashMap<>();

    private RefusalMessages() {}

    static void send(ServerPlayer player, String text) {
        // Holding right-click on a den, or clicking Start repeatedly, fires every few ticks.
        int now = player.server.getTickCount();
        Integer last = LAST_SENT.get(player);
        if (last != null && now - last < COOLDOWN_TICKS) {
            return;
        }
        LAST_SENT.put(player, now);
        // Server-only mod: no translation keys reach the client, so use a literal message.
        player.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.RED));
    }
}
