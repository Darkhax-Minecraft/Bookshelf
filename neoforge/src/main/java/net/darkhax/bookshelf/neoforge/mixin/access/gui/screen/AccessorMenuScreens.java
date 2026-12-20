package net.darkhax.bookshelf.neoforge.mixin.access.gui.screen;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MenuScreens.class)
public interface AccessorMenuScreens {

    @Invoker("register")
    static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry, MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        throw new IllegalStateException("Mixin failed to apply.");
    }
}
