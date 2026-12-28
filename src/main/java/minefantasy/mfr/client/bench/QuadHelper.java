/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.client.bench;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Draws a flat, upward facing textured quad from the block atlas (forge coals, trough water) */
final class QuadHelper {

	private QuadHelper() {}

	static TextureAtlasSprite sprite(ResourceLocation texture)
	{
		return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
	}

	/** Coordinates in block pixels (0-16) */
	static void topQuad(PoseStack poseStack, VertexConsumer consumer, TextureAtlasSprite sprite, float x0, float z0, float x1, float z1,
			float y, int colour, int alpha, int light)
	{
		Matrix4f pose = poseStack.last().pose();
		Matrix3f normal = poseStack.last().normal();
		int r = colour >> 16 & 255;
		int g = colour >> 8 & 255;
		int b = colour & 255;
		// 1.21 sprite coordinates are fractions of the sprite, not pixels
		float u0 = sprite.getU(x0 / 16F);
		float u1 = sprite.getU(x1 / 16F);
		float v0 = sprite.getV(z0 / 16F);
		float v1 = sprite.getV(z1 / 16F);
		float px0 = x0 / 16F, px1 = x1 / 16F, pz0 = z0 / 16F, pz1 = z1 / 16F, py = y / 16F;
		vertex(consumer, pose, normal, px0, py, pz0, r, g, b, alpha, u0, v0, light);
		vertex(consumer, pose, normal, px0, py, pz1, r, g, b, alpha, u0, v1, light);
		vertex(consumer, pose, normal, px1, py, pz1, r, g, b, alpha, u1, v1, light);
		vertex(consumer, pose, normal, px1, py, pz0, r, g, b, alpha, u1, v0, light);
	}

	private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float x, float y, float z,
			int r, int g, int b, int a, float u, float v, int light)
	{
		org.joml.Vector3f up = normal.transform(new org.joml.Vector3f(0F, 1F, 0F));
		consumer.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
				.setNormal(up.x(), up.y(), up.z());
	}
}
