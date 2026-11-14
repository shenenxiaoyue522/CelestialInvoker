package com.xiaoyue.celestial_invoker.content.generic.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.xiaoyue.celestial_invoker.content.client.helper.ClientHelper;
import com.xiaoyue.celestial_invoker.content.common.Bindings;
import com.xiaoyue.celestial_invoker.content.common.entry.ArmorSetEntry;
import com.xiaoyue.celestial_invoker.content.common.entry.AttributeAdder;
import com.xiaoyue.celestial_invoker.content.generic.item.api.ISetHandler;
import com.xiaoyue.celestial_invoker.invoker.tooltip.SubscribeTooltip;
import com.xiaoyue.celestial_invoker.invoker.tooltip.TooltipEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CelestialArmorItem extends ArmorItem {

    @SubscribeTooltip(id = "set_effect")
    public static TooltipEntry setEffectTooltip = TooltipEntry.define("Set effect: ");
    @SubscribeTooltip(id = "alt_down")
    public static TooltipEntry altDownTooltip = TooltipEntry.define("Press [%s] to display set effects");
    public static final EnumMap<Type, UUID> ARMOR_MODIFIER_UUID_PER_TYPE = Util.make(new EnumMap<>(Type.class), (map) -> {
        map.put(Type.BOOTS, UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B"));
        map.put(Type.LEGGINGS, UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D"));
        map.put(Type.CHESTPLATE, UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E"));
        map.put(Type.HELMET, UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150"));
    });

    public CelestialArmorItem(ArmorMaterial material, Type pType, Properties pProperties) {
        super(material, pType, pProperties);
    }

    @Override
    public final void appendHoverText(ItemStack stack, @Nullable Level pLevel, List<Component> list, TooltipFlag pIsAdvanced) {
        this.addTooltips(stack, list, type.getSlot());
        if (getArmorSet() != null) {
            if (ClientHelper.hasAltDown() || !requiredAltDown()) {
                Player player = ClientHelper.getPlayer();
                list.add(getSetTitle(player));
                addSetTooltips(stack, list);
                Set<Type> types = getArmorSet().getSet().keySet();
                if (!types.isEmpty()) {
                    list.add(Component.empty());
                }
                types.forEach(type -> {
                    ItemEntry<? extends Item> entry = getArmorSet().getSet().get(type);
                    if (entry != null) {
                        MutableComponent cmp = Component.literal("> ").append(entry.get().getDescription())
                                .withStyle(hasSetArmor(player, type) ? ChatFormatting.GREEN : ChatFormatting.GRAY);
                        list.add(cmp);
                    }
                });
            } else if (requiredAltDown()) {
                list.add(altDownTooltip.withGray(Component.literal("ALT").withStyle(ChatFormatting.YELLOW)));
            }
        }
    }

    public void addTooltips(ItemStack stack, List<Component> list, EquipmentSlot slot) {
    }

    public boolean requiredAltDown() {
        return true;
    }

    public MutableComponent getSetName() {
        return Component.literal("");
    }

    private MutableComponent getSetTitle(Player player) {
        Component end = getSetName().append(" (" + getSetArmorCount(player) + "/" + getRequiredCount() + ")")
                .withStyle(ChatFormatting.GRAY);
        return setEffectTooltip.get().append(" ").append(end);
    }

    public void addSetTooltips(ItemStack stack, List<Component> list) {
    }

    public int getRequiredCount() {
        return this instanceof ISetHandler handler ? handler.requiredCount() : getArmorSet().getSet().size();
    }

    @Override
    public final Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot pEquipmentSlot) {
        return ImmutableMultimap.of();
    }

    @Override
    public final Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> modify = LinkedHashMultimap.create();
        if (slot.equals(this.type.getSlot())) {
            UUID uuid = ARMOR_MODIFIER_UUID_PER_TYPE.get(this.type);
            DefenseData extra = this.getExtraDefense(stack);
            float defense = this.getDefense() + extra.armor;
            float toughness = this.getToughness() + extra.toughness;
            float knockbackResistance = this.knockbackResistance + extra.knockbackResistance;
            AttributeAdder entry = AttributeAdder.builder().uuid(uuid);
            entry.attr(Attributes.ARMOR).name("Armor modifier").value(defense).toMap(modify)
                    .attr(Attributes.ARMOR_TOUGHNESS).name("Armor toughness").value(toughness).toMap(modify);
            if (knockbackResistance > 0.0F) {
                entry.attr(Attributes.KNOCKBACK_RESISTANCE).name("Armor knockback resistance").value(knockbackResistance).toMap(modify);
            }
            this.getAttributes(slot, stack, modify);
        }
        return modify;
    }

    protected DefenseData getExtraDefense(ItemStack stack) {
        return new DefenseData(0f, 0f, 0f);
    }

    protected void getAttributes(EquipmentSlot slot, ItemStack stack, Multimap<Attribute, AttributeModifier> modify) {
    }

    @Override
    public final void inventoryTick(ItemStack pStack, Level pLevel, Entity entity, int pSlotId, boolean selected) {
        if (!(entity instanceof LivingEntity self)) return;
        this.onInventoryTick(pStack, pLevel, self, type.getSlot(), selected, Bindings.isArmorSlotIndex(pSlotId));
    }

    public void onInventoryTick(ItemStack stack, Level level, LivingEntity entity, EquipmentSlot slot, boolean selected, boolean current) {
    }

    public int getSetArmorCount(@Nullable LivingEntity entity) {
        if (entity == null) return 0;
        return getArmorSet().getSetArmorCount(entity);
    }

    public boolean hasSetArmor(@Nullable LivingEntity entity, Type slot) {
        if (entity == null) return false;
        ItemStack stack = entity.getItemBySlot(slot.getSlot());
        if (stack.isEmpty()) return false;
        return isSetArmor(stack, slot);
    }

    public boolean isSetArmor(ItemStack stack, Type slot) {
        ItemEntry<? extends Item> entry = getArmorSet().getSet().get(slot);
        if (entry == null) return false;
        return stack.is(entry.get());
    }

    public ArmorSetEntry<? extends Item> getArmorSet() {
        return null;
    }

    public record DefenseData(float armor, float toughness, float knockbackResistance) {
    }
}
