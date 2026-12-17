package pl.cooldown;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class CooldownMod implements ClientModInitializer {
    private record Active(Text name, long end) {}

    private static final Map<Identifier, Text> NAMES = new HashMap<>();
    private static final Map<Identifier, Active> ACTIVE = new LinkedHashMap<>();

    @Override
    public void onInitializeClient() {
        // Zapamiętuje nazwy itemów, żeby działało też po zużyciu ostatniej sztuki
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            var inv = client.player.getInventory();
            for (int i = 0; i < inv.size(); i++) remember(client, inv.getStack(i));
            remember(client, client.player.getOffHandStack());
            remember(client, client.player.getMainHandStack());
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ACTIVE.clear();
            NAMES.clear();
        });

        HudElementRegistry.addLast(Identifier.of("cooldownhud", "list"), (context, tickCounter) -> {
            long now = System.currentTimeMillis();
            ACTIVE.values().removeIf(a -> a.end() <= now);
            var font = MinecraftClient.getInstance().textRenderer;
            int y = 5;
            for (Active a : ACTIVE.values()) {
                String time = String.format(Locale.ROOT, ": %.1fs", (a.end() - now) / 1000.0);
                context.drawTextWithShadow(font, a.name().copy().append(time), 5, y, 0xFFFFFFFF);
                y += 11;
            }
        });
    }

    private static void remember(MinecraftClient client, ItemStack stack) {
        if (stack.isEmpty()) return;
        NAMES.put(client.player.getItemCooldownManager().getGroup(stack), stack.getName());
    }

    public static void onCooldown(Object manager, Identifier group, int ticks) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || manager != (Object) client.player.getItemCooldownManager()) return;
        if (ticks <= 0) {
            ACTIVE.remove(group);
            return;
        }
        Text name = NAMES.getOrDefault(group, Registries.ITEM.get(group).getName());
        ACTIVE.put(group, new Active(name, System.currentTimeMillis() + ticks * 50L));
    }
}
