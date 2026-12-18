package asd.fred.wynncraft_spell_caster;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;

import java.util.List;

public class Utils {
    public static boolean isArcher(Minecraft client) {
        assert client.player != null;
        ItemStack heldItem = client.player.getMainHandItem();

        List<Component> tooltip = heldItem.getTooltipLines(Item.TooltipContext.EMPTY, client.player, TooltipFlag.NORMAL);

        for (Component line : tooltip) {
            if (line.getString().contains("Archer/Hunter"))
                return true;
        }
        return false;
    }
}
