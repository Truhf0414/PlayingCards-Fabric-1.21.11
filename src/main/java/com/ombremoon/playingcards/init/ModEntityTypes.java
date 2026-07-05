package com.ombremoon.playingcards.init;

import com.ombremoon.playingcards.PlayingCards;
import com.ombremoon.playingcards.entity.EntityCard;
import com.ombremoon.playingcards.entity.EntityCardDeck;
import com.ombremoon.playingcards.entity.EntityDice;
import com.ombremoon.playingcards.entity.EntityPokerChip;
import com.ombremoon.playingcards.entity.EntitySeat;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntityTypes {
    public static EntityType<EntityCard> CARD;
    public static EntityType<EntityCardDeck> CARD_DECK;
    public static EntityType<EntityPokerChip> POKER_CHIP;
    public static EntityType<EntityDice> DICE;
    public static EntityType<EntitySeat> SEAT;

    public static void init() {
        // Explicit type witnesses pin each Builder<T>; without them the chained
        // of(...).sized(...) leaves T unbound and register()'s inference cascades to failure.
        CARD = register("card", EntityType.Builder.<EntityCard>of(EntityCard::new, MobCategory.MISC).sized(0.5F, 0.5F));
        CARD_DECK = register("card_deck", EntityType.Builder.<EntityCardDeck>of(EntityCardDeck::new, MobCategory.MISC).sized(0.5F, 0.5F));
        POKER_CHIP = register("poker_chip", EntityType.Builder.<EntityPokerChip>of(EntityPokerChip::new, MobCategory.MISC).sized(0.3F, 0.3F));
        DICE = register("dice", EntityType.Builder.<EntityDice>of(EntityDice::new, MobCategory.MISC).sized(0.3F, 0.3F));
        SEAT = register("seat", EntityType.Builder.<EntitySeat>of(EntitySeat::new, MobCategory.MISC).sized(0.0F, 0.0F));
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        Identifier identifier = Identifier.fromNamespaceAndPath(PlayingCards.MODID, name);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, identifier);
        EntityType<T> type = builder.build(key);
        // Identifier overload (<V, T extends V>) decouples the wildcard registry element
        // type from the concrete EntityType<T>, which the ResourceKey<V> overload can't infer.
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, identifier, type);
    }
}
