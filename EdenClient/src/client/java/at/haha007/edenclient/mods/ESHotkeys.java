package at.haha007.edenclient.mods;


import at.haha007.edenclient.EdenClient;
import at.haha007.edenclient.annotations.Mod;
import at.haha007.edenclient.callbacks.InventoryKeyCallback;
import at.haha007.edenclient.callbacks.WorldKeyCallback;
import at.haha007.edenclient.command.CommandManager;
import at.haha007.edenclient.mixinterface.IAnvilScreen;
import at.haha007.edenclient.utils.PlayerUtils;
import at.haha007.edenclient.utils.Scheduler;
import at.haha007.edenclient.utils.config.ConfigSubscriber;
import at.haha007.edenclient.utils.config.PerWorldConfig;
import at.haha007.edenclient.utils.screen.PressKeyScreen;
import at.haha007.edenclient.utils.tasks.TaskManager;
import at.haha007.edenclient.utils.tasks.WaitForInventoryTask;
import at.haha007.edenclient.utils.tasks.WaitForTicksTask;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.regex.Pattern;

import static at.haha007.edenclient.command.CommandManager.literal;

@Mod
public class ESHotkeys {
    @ConfigSubscriber("25")
    private int key;
    private static final int HOTBAR_SLOT = 8;

    public ESHotkeys() {
        registerCommand();
        WorldKeyCallback.EVENT.register(this::onWorldKey, getClass());
        InventoryKeyCallback.EVENT.register(this::onInvKey, getClass());
        PerWorldConfig.get().register(this, "ESHotkeys");
    }


    private void registerCommand() {
        CommandManager.register(literal("eeshotkey").then(literal("set-key").executes(_ -> {
                    EdenClient.getMod(Scheduler.class).scheduleSyncDelayed(() ->
                            Minecraft.getInstance().gui.setScreen(new PressKeyScreen(k -> ESHotkeys.this.key = k)), 1);
                    return 1;
                })),
                "Hotkey for opening the ES Wireless Terminal.");
    }

    private boolean onInvKey(KeyEvent keyEvent, AbstractContainerScreen<?> abstractContainerScreen) {
        Screen screen = Minecraft.getInstance().gui.screen();

        if (!(screen instanceof ContainerScreen cs)) {
            return false;
        }

        Container container = cs.getMenu().getContainer();

        if (container.getContainerSize() != 54) {
            return false;
        }

        if (!isESSystem(container)) {
            return false;
        }


        TaskManager taskManager = new TaskManager();
        taskManager.then(() -> PlayerUtils.clickSlot(49));
        taskManager.then(new WaitForInventoryTask(Pattern.compile("Suche")).then(new WaitForTicksTask(1)).then(() -> {
            Screen screen1 = Minecraft.getInstance().gui.screen();
            if (!(screen1 instanceof IAnvilScreen anvil)) {
                return;
            }
            String keyString = InputConstants.getKey(keyEvent).getDisplayName().getString().toLowerCase();
            keyString.codePoints().forEach(c -> anvil.edenClient$name().charTyped(new CharacterEvent(c)));

        }));
        taskManager.start();
        return true;

    }

    private boolean onWorldKey(KeyEvent keyEvent) {

        if (key == InputConstants.KEY_ESCAPE) {
            return false;
        }

        if (keyEvent.key() != key) {
            return false;
        }

        LocalPlayer player = PlayerUtils.getPlayer();
        Inventory inventory = player.getInventory();
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;


        if (connection == null || gameMode == null) {
            return false;
        }

        int selectedSlot = inventory.getSelectedSlot();

        if (isWirelessTermainal(inventory.getItem(8))) {
            connection.send(new ServerboundSetCarriedItemPacket(8));
            connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, 0, 0));
            connection.send(new ServerboundSetCarriedItemPacket(selectedSlot));
            return true;
        }

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (!isWirelessTermainal(item)) {
                continue;
            }

            int containerSlot = i < 9 ? i + 36 : i;


            gameMode.handleContainerInput(player.inventoryMenu.containerId, containerSlot, HOTBAR_SLOT, ContainerInput.SWAP, player);

            connection.send(new ServerboundSetCarriedItemPacket(8));
            connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, 0, 0));
            connection.send(new ServerboundSetCarriedItemPacket(selectedSlot));
            break;
        }

        return true;
    }

    private boolean isESSystem(Container container) {
        ItemStack stack = container.getItem(49);

        RegistryOps<Tag> nbtOps = RegistryOps.create(NbtOps.INSTANCE, PlayerUtils.getPlayer().registryAccess());
        Tag tag = ItemStack.CODEC.encodeStart(nbtOps, stack).result().orElse(null);

        if (tag == null) {
            return false;
        }

        return tag.asCompound().map(compoundTag -> compoundTag.get("components")).flatMap(Tag::asCompound)
                .map(compoundTag -> compoundTag.get("minecraft:custom_data")).flatMap(Tag::asCompound)
                .map(compoundTag -> compoundTag.get("PublicBukkitValues")).flatMap(Tag::asCompound)
                .map(compoundTag -> compoundTag.contains("edenstorage:if-uuid")).orElse(false);

    }

    private boolean isWirelessTermainal(ItemStack stack) {
        RegistryOps<Tag> nbtOps = RegistryOps.create(NbtOps.INSTANCE, PlayerUtils.getPlayer().registryAccess());
        Tag tag = ItemStack.CODEC.encodeStart(nbtOps, stack).result().orElse(null);

        if (tag == null) {
            return false;
        }

        return tag.asCompound().map(compoundTag -> compoundTag.get("components")).flatMap(Tag::asCompound)
                .map(compoundTag -> compoundTag.get("minecraft:custom_data")).flatMap(Tag::asCompound)
                .map(compoundTag -> compoundTag.get("PublicBukkitValues")).flatMap(Tag::asCompound)
                .map(compoundTag -> compoundTag.contains("edenstorage:world")).orElse(false);

    }


}
