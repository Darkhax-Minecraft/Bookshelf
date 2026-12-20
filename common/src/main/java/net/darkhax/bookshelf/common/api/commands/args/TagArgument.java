package net.darkhax.bookshelf.common.api.commands.args;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Registry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TagArgument implements SerializableArgument<TagKey<?>> {

    @SuppressWarnings("NullableProblems")
    private static final MapCodec<TagArgument> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(ResourceKey.REGISTRY_CODEC.fieldOf("registry").forGetter(o -> o.registryKey)).apply(i, TagArgument::new));
    private static final StreamCodec<ByteBuf, TagArgument> STREAM_CODEC = StreamCodec.composite(ResourceKey.REGISTRY_STREAM_CODEC, o -> o.registryKey, TagArgument::new);
    private static final Collection<String> EXAMPLES = List.of("foo:bar", "foo:bar/abc", "foo:bar_123");
    public static final SerializableArgument.Type<TagArgument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);

    private final ResourceKey<? extends Registry<?>> registryKey;

    private TagArgument(ResourceKey<? extends Registry<?>> registryKey) {
        this.registryKey = registryKey;
    }

    @NonNull
    @Override
    public TagKey<?> parse(@NonNull StringReader reader, @NonNull ParseContext context) throws CommandSyntaxException {
        final Identifier tagId = Identifier.read(reader);
        return TagKey.create(this.registryKey, tagId);
    }

    @NonNull
    @Override
    public CompletableFuture<Suggestions> listSuggestions(@NonNull CommandContext<? extends SuggestionContext> context, @NonNull SuggestionsBuilder builder) {
        return context.getSource().suggestRegistryElements(context, this.registryKey, SuggestionContext.ElementSuggestionType.TAGS_WITHOUT_PREFIX, builder);
    }

    @NonNull
    @Override
    public Type<? extends SerializableArgument<TagKey<?>>> type() {
        return null;
    }

    @NonNull
    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
