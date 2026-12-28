package de.coldessential;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public class ColdEssential implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("coldessential", "main"));
        // Anfangs keine Taste belegt
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.coldessential.open", InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEY.getCode(), category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new MenuScreen());
        });
    }
}
