package net.darkhax.bookshelf.common.impl.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;

public class TranslateCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build(CommandBuildContext context) {
        return Commands.literal("translate").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("key", StringArgument.word()).executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.translatable(StringArgument.getString(ctx, "key")), false);
            return Command.SINGLE_SUCCESS;
        }));
    }
}
