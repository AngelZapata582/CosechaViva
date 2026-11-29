package com.bigdragon.cosechaviva.recipe;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * Receta sin forma de cocina ({@code cosechaviva:kitchen}): igual que la vanilla, pero devuelve bien los recipientes.
 * <ul>
 * <li>La botella de agua (una poción) devuelve la botella vacía; vanilla no lo hace.</li>
 * <li>Si el resultado va en un recipiente (tazón, botella: {@code use_remainder}), uno de los recipientes devueltos se
 * queda en el resultado. Así "arroz cocido + frijoles cocidos" devuelve un solo tazón y "fresas + botella de agua"
 * no devuelve ninguna botella.</li>
 * <li>{@code extra_remainder}: algo más que se devuelve (la mazorca da la hoja y además un grano).</li>
 * </ul>
 * La especificación pedía una receta personalizada mínima si los datos no bastaban: en 26.3 la poción de agua no
 * tiene {@code craftRemainder} y Fabric no tiene un gancho para cambiarlo sin mixin.
 */
public class KitchenRecipe extends ShapelessRecipe {
	public static final MapCodec<KitchenRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.info),
			CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.book),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.resultTemplate),
			Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(o -> o.ingredientList),
			ItemStackTemplate.CODEC.optionalFieldOf("extra_remainder").forGetter(o -> o.extraRemainder))
			.apply(i, KitchenRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, KitchenRecipe> STREAM_CODEC = StreamCodec.composite(
			Recipe.CommonInfo.STREAM_CODEC, o -> o.info,
			CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o -> o.book,
			ItemStackTemplate.STREAM_CODEC, o -> o.resultTemplate,
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), o -> o.ingredientList,
			ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), o -> o.extraRemainder,
			KitchenRecipe::new);
	public static final RecipeSerializer<KitchenRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Recipe.CommonInfo info;
	private final CraftingRecipe.CraftingBookInfo book;
	private final ItemStackTemplate resultTemplate;
	private final List<Ingredient> ingredientList;
	private final Optional<ItemStackTemplate> extraRemainder;

	public KitchenRecipe(Recipe.CommonInfo info, CraftingRecipe.CraftingBookInfo book, ItemStackTemplate result, List<Ingredient> ingredients,
			Optional<ItemStackTemplate> extraRemainder) {
		super(info, book, result, ingredients);
		this.info = info;
		this.book = book;
		this.resultTemplate = result;
		this.ingredientList = ingredients;
		this.extraRemainder = extraRemainder;
	}

	public Optional<ItemStackTemplate> extraRemainder() {
		return extraRemainder;
	}

	@Override
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public RecipeSerializer<ShapelessRecipe> getSerializer() {
		return (RecipeSerializer) SERIALIZER;
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		NonNullList<ItemStack> out = CraftingRecipe.defaultCraftingReminder(input);
		for (int slot = 0; slot < out.size(); slot++) {
			ItemStack in = input.getItem(slot);
			if (in.is(Items.POTION) && in.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)) {
				out.set(slot, new ItemStack(Items.GLASS_BOTTLE));
			}
		}
		// El recipiente del resultado sale de lo que se devuelve.
		UseRemainder container = resultTemplate.create().get(DataComponents.USE_REMAINDER);
		if (container != null) {
			ItemStack kept = container.convertInto().create();
			for (int slot = 0; slot < out.size(); slot++) {
				if (ItemStack.isSameItem(out.get(slot), kept)) {
					out.set(slot, ItemStack.EMPTY);
					break;
				}
			}
		}
		// Lo extra va en la primera casilla libre (si no hay, en la de cualquier ingrediente que no devuelva nada).
		extraRemainder.ifPresent(extra -> {
			for (int slot = 0; slot < out.size(); slot++) {
				if (out.get(slot).isEmpty() && !input.getItem(slot).isEmpty()) {
					out.set(slot, extra.create());
					return;
				}
			}
		});
		return out;
	}
}
