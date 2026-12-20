package net.darkhax.bookshelf.common.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.darkhax.bookshelf.common.api.commands.args.FontArgument;
import net.darkhax.bookshelf.common.api.util.CommandHelper;
import net.darkhax.bookshelf.common.api.util.TextHelper;
import net.darkhax.bookshelf.common.mixin.access.block.AccessorBannerBlockEntity;
import net.darkhax.bookshelf.common.mixin.access.block.AccessorBaseContainerBlockEntity;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.entity.*;

import java.util.function.UnaryOperator;

public class FontCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        final LiteralArgumentBuilder<CommandSourceStack> font = Commands.literal("font").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));

        LiteralArgumentBuilder<CommandSourceStack> rename = Commands.literal("rename");
        rename.then(FontArgument.argument().executes(FontCommand::renameItemWithFont));
        rename.then(Commands.argument("target", EntityArgument.entity()).then(FontArgument.argument().executes(FontCommand::renameItemWithFont)));
        font.then(rename);

        LiteralArgumentBuilder<CommandSourceStack> book = Commands.literal("book");
        book.then(FontArgument.argument().executes(FontCommand::changeBookFont));
        book.then(Commands.argument("target", EntityArgument.entity()).then(FontArgument.argument().executes(FontCommand::changeBookFont)));
        font.then(book);

        font.then(Commands.literal("block").then(FontArgument.argument().then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(FontCommand::renameBlockWithFont))));
        font.then(Commands.literal("say").then(FontArgument.argument().then(Commands.argument("message", MessageArgument.message()).executes(FontCommand::speakWithFont))));
        return font;
    }

    private static int speakWithFont(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final Identifier fontId = FontArgument.get(context);
        final Component inputMessage = TextHelper.applyFont(MessageArgument.getMessage(context, "message"), fontId);
        final Component txtMessage = Component.translatable("chat.type.announcement", context.getSource().getDisplayName(), inputMessage);
        context.getSource().getServer().getPlayerList().broadcastSystemMessage(txtMessage, false);
        return 0;
    }

    private static int renameItemWithFont(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {

        final Identifier fontId = FontArgument.get(context);
        final Entity target = CommandHelper.getEntityOrSender("target", context);

        if (target instanceof LivingEntity living) {
            final ItemStack stack = living.getMainHandItem();
            if (stack.isEmpty()) {
                context.getSource().sendFailure(Component.translatable("commands.bookshelf.hand.error.not_air"));
                return 0;
            }
            stack.set(DataComponents.CUSTOM_NAME, TextHelper.applyFont(stack.getHoverName().copy(), fontId));
            return 1;
        }
        context.getSource().sendFailure(Component.translatable("commands.bookshelf.font.bad_sender"));
        return 0;
    }

    private static int renameBlockWithFont(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final ServerLevel world = context.getSource().getLevel();
        final Identifier fontId = FontArgument.get(context);
        final BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
        final BlockEntity tile = world.getBlockEntity(pos);
        if (tile != null && tile.hasLevel()) {
            switch (tile) {
                case BaseContainerBlockEntity container when tile instanceof AccessorBaseContainerBlockEntity accessor ->
                        accessor.bookshelf$name(TextHelper.applyFont(container.getName().copy(), fontId));
                case SignBlockEntity sign -> {
                    if (sign.getLevel() != null) {
                        final UnaryOperator<SignText> signFunc = applySignFont(fontId);
                        sign.updateText(signFunc, SignTextSlot.FRONT);
                        sign.updateText(signFunc, SignTextSlot.BACK);
                        sign.getLevel().sendBlockUpdated(sign.getBlockPos(), sign.getBlockState(), sign.getBlockState(), 3);
                    }
                }
                case BannerBlockEntity banner when banner.hasCustomName() && banner instanceof AccessorBannerBlockEntity accessor ->
                        accessor.bookshelf$setName(TextHelper.applyFont(banner.getCustomName(), fontId));
                default ->
                        context.getSource().sendFailure(Component.translatable("commands.bookshelf.font.unsupported_block", tile.getBlockState().getBlock().getName()));
            }
        }
        return 1;
    }

    private static UnaryOperator<SignText> applySignFont(Identifier fontId) {
        return text -> {
            final SignText.Mutable signText = text.asMutable();
            signText.modifyLines(msg -> TextHelper.applyFont(msg, fontId));
            return signText.asImmutable();
        };
    }

    private static int changeBookFont(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final Identifier fontId = FontArgument.get(context);
        final Entity target = CommandHelper.getEntityOrSender("target", context);
        if (target instanceof LivingEntity living) {
            final ItemStack stack = living.getMainHandItem();
            if (stack.isEmpty()) {
                context.getSource().sendFailure(Component.translatable("commands.bookshelf.hand.error.not_air"));
                return 0;
            }
            final WrittenBookContent bookContent = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
            if (bookContent == null) {
                context.getSource().sendFailure(Component.translatable("commands.bookshelf.font.not_book"));
                return 0;
            }
            stack.set(DataComponents.WRITTEN_BOOK_CONTENT, TextHelper.applyBookFont(bookContent, fontId));
            return 1;
        }
        context.getSource().sendFailure(Component.translatable("commands.bookshelf.font.bad_sender"));
        return 0;
    }
}
