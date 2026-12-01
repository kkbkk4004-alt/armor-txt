package com.exactarmortexture.mixin;

import com.exactarmortexture.ExactArmorConfig;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every worn armor piece (players, mobs, armor stands) is drawn through
 * EquipmentRenderer.render in 1.21.4. The base layers come from the resource pack's
 * equipment definition and texture; trim, glint and dye tint are added on top.
 * We strip those extras so only the pack's texture is visible.
 */
@Mixin(EquipmentRenderer.class)
public abstract class EquipmentRendererMixin {

	private static final String RENDER_7 =
			"render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;"
					+ "Lnet/minecraft/registry/RegistryKey;"
					+ "Lnet/minecraft/client/model/Model;"
					+ "Lnet/minecraft/item/ItemStack;"
					+ "Lnet/minecraft/client/util/math/MatrixStack;"
					+ "Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

	private static final String RENDER_8 =
			"render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;"
					+ "Lnet/minecraft/registry/RegistryKey;"
					+ "Lnet/minecraft/client/model/Model;"
					+ "Lnet/minecraft/item/ItemStack;"
					+ "Lnet/minecraft/client/util/math/MatrixStack;"
					+ "Lnet/minecraft/client/render/VertexConsumerProvider;I"
					+ "Lnet/minecraft/util/Identifier;)V";

	/** Swap the stack for a copy without trim / glint so the renderer never draws them. */
	@ModifyVariable(method = {RENDER_7, RENDER_8}, at = @At("HEAD"), argsOnly = true)
	private ItemStack exactarmortexture$stripOverlays(ItemStack stack) {
		ExactArmorConfig config = ExactArmorConfig.get();
		if (!config.enabled) {
			return stack;
		}

		boolean removeTrim = config.hideTrims && stack.contains(DataComponentTypes.TRIM);
		boolean removeGlint = config.hideGlint && stack.hasGlint();
		if (!removeTrim && !removeGlint) {
			return stack;
		}

		ItemStack copy = stack.copy();
		if (removeTrim) {
			copy.remove(DataComponentTypes.TRIM);
		}
		if (removeGlint) {
			copy.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, Boolean.FALSE);
		}
		return copy;
	}

	/**
	 * Dyeable (leather) layers get multiplied by a tint. Return plain white instead,
	 * but keep 0 as 0 because the renderer treats it as "skip this layer".
	 */
	@Inject(method = "getDyeColor", at = @At("RETURN"), cancellable = true)
	private static void exactarmortexture$untinted(EquipmentModel.Layer layer, int dyeColor,
	                                               CallbackInfoReturnable<Integer> cir) {
		ExactArmorConfig config = ExactArmorConfig.get();
		if (config.enabled && config.ignoreDye && cir.getReturnValueI() != 0) {
			cir.setReturnValue(-1); // 0xFFFFFFFF = opaque white, no tint
		}
	}
}
