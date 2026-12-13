package org.hp.wuxingrealm.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hp.wuxingrealm.Wuxingrealm;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Wuxingrealm.MOD_ID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.wuxingrealm.main"))
            .icon(() -> ModBlocks.SEAL_BREAKER.get().getDefaultInstance())
            .displayItems((parameters, output) -> ModBlocks.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());

    private ModTabs() {
    }

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
