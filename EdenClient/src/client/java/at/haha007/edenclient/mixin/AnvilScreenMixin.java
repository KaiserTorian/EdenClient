package at.haha007.edenclient.mixin;

import at.haha007.edenclient.mixinterface.IAnvilScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AnvilScreen.class)
public class AnvilScreenMixin implements IAnvilScreen {

    @Shadow
    private EditBox name;

    @Override
    public EditBox edenClient$name() {
        return name;
    }
}
