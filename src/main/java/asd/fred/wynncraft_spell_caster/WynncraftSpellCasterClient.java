package asd.fred.wynncraft_spell_caster;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class WynncraftSpellCasterClient implements ClientModInitializer, ClientLifecycleEvents.ClientStarted, ClientLifecycleEvents.ClientStopping, ClientTickEvents.EndTick {
    public static final Logger logger = LoggerFactory.getLogger("wynncraft-spell-caster");
    private static final List<Boolean> spell1_clicks = Arrays.asList(true, false, true);
    private static final List<Boolean> spell2_clicks = Arrays.asList(true, true, true);
    private static final List<Boolean> spell3_clicks = Arrays.asList(true, false, false);
    private static final List<Boolean> spell4_clicks = Arrays.asList(true, true, false);
    private static final List<Boolean> melee_clicks = List.of(false);
    private static boolean check_melee = true;
    public static KeyMapping spell1_key, spell2_key, spell3_key, spell4_key, melee_key;
    public static KeyMapping config_key;
    public static Config.ConfigData config_data;
    public static ClickQueue clickQueue;

    @Override
    public void onInitializeClient() {
        config_data = Config.getConfigData();
        registerKeybinds();
        ClientLifecycleEvents.CLIENT_STARTED.register(this);
        ClientTickEvents.END_CLIENT_TICK.register(this);
        ClientLifecycleEvents.CLIENT_STOPPING.register(this);
    }

    @Override
    public void onClientStarted(Minecraft client) {
        clickQueue = new ClickQueue(client);
    }

    @Override
    public void onClientStopping(Minecraft client) {
        clickQueue.stop();
    }

    @Override
    public void onEndTick(Minecraft client) {
        if (config_key.isDown()) {
            config_key.setDown(false);
            client.gui.setScreen(Config.createConfigScreen(client.gui.screen()));
        }

        checkSpellKey(spell1_key, spell1_clicks, false);
        checkSpellKey(spell2_key, spell2_clicks, false);
        checkSpellKey(spell3_key, spell3_clicks, false);
        checkSpellKey(spell4_key, spell4_clicks, false);
        if (check_melee)
            checkSpellKey(melee_key, melee_clicks, config_data.repeat_melee);
        // Wait a tick between melee checks
        if (melee_key.isDown())
            check_melee = !check_melee;
        else
            check_melee = true;
    }

    private void registerKeybinds() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("wynncraft-spell-caster", "spell"));

        config_key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wynncraft-spell-caster.config", InputConstants.UNKNOWN.getValue(), category));

        spell1_key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wynncraft-spell-caster.spell.first", InputConstants.UNKNOWN.getValue(), category));
        spell2_key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wynncraft-spell-caster.spell.second", InputConstants.UNKNOWN.getValue(), category));
        spell3_key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wynncraft-spell-caster.spell.third", InputConstants.UNKNOWN.getValue(), category));
        spell4_key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wynncraft-spell-caster.spell.fourth", InputConstants.UNKNOWN.getValue(), category));
        melee_key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wynncraft-spell-caster.spell.melee", InputConstants.UNKNOWN.getValue(), category));
    }

    private void checkSpellKey(KeyMapping spell_key, Collection<Boolean> spell_clicks, boolean repeatable) {
        if (spell_key.isDown()) {
            if (clickQueue.isEmpty())
                clickQueue.add_clicks(spell_clicks);

            if (!repeatable)
                spell_key.setDown(false);
        }
    }
}
