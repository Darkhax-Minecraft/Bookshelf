package net.darkhax.bookshelf.common.api.commands.args;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.darkhax.bookshelf.common.api.service.Services;
import net.darkhax.bookshelf.common.api.text.font.BuiltinFonts;
import net.darkhax.bookshelf.common.api.util.TextHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class FontArgument implements SerializableArgument.ContextFree<Identifier> {

    public static final FontArgument ARGUMENT = new FontArgument();
    public static final SerializableArgument.Type<FontArgument> TYPE = SerializableArgument.singletonType(ARGUMENT);
    private static final Set<String> EXAMPLES = Set.of(BuiltinFonts.DEFAULT.identifier().toString(), BuiltinFonts.ALT.identifier().toString(), BuiltinFonts.ILLAGER.identifier().toString());

    public static Identifier get(CommandContext<CommandSourceStack> context) {
        return get("font", context);
    }

    public static Identifier get(String argName, CommandContext<CommandSourceStack> context) {
        return context.getArgument(argName, Identifier.class);
    }

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument() {
        return argument("font");
    }

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(String argName) {
        return Commands.argument(argName, ARGUMENT.toBrigadier());
    }

    @NonNull
    @Override
    public Identifier parse(@NonNull StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }

    @NonNull
    @Override
    public Type<? extends ContextFree<Identifier>> type() {
        return TYPE;
    }

    @NonNull
    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @NonNull
    @Override
    public CompletableFuture<Suggestions> listSuggestions(@NonNull CommandContext<? extends SuggestionContext> context, @NonNull SuggestionsBuilder builder) {
        if (Services.PLATFORM.isPhysicalClient()) {
            return SuggestionContext.suggestResource(TextHelper.getRegisteredFonts(), builder);
        }
        return SuggestionContext.suggestResource(BuiltinFonts.FONT_IDS, builder);
    }
}