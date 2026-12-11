/*
 * Copyright © 2024 moehreag <moehreag@gmail.com> & Contributors
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient, a fork of AxolotlClient.
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 *
 * For more information, see the LICENSE file.
 */

package io.github.dolphinclient.mixin;

import java.nio.FloatBuffer;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.dolphinclient.DolphinClient;
import io.github.dolphinclient.bridge.impl.ClientRenderContextImpl;
import io.github.dolphinclient.modules.blur.MenuBlur;
import io.github.dolphinclient.modules.blur.MotionBlur;
import io.github.dolphinclient.modules.freelook.Freelook;
import io.github.dolphinclient.modules.hud.HudManager;
import io.github.dolphinclient.modules.hud.gui.hud.vanilla.CrosshairHud;
import io.github.dolphinclient.modules.hypixel.Skyblock;
import io.github.dolphinclient.modules.sky.SkyboxManager;
import io.github.dolphinclient.modules.unfocusedFpsLimiter.UnfocusedFpsLimiter;
import io.github.dolphinclient.modules.zoom.Zoom;
import io.github.dolphinclient.util.notifications.Notifications;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

	@Shadow
	private Minecraft minecraft;
	@Shadow
	private float fogRed;
	@Shadow
	private float fogGreen;
	@Shadow
	private float fogBlue;
	@Shadow
	private boolean thiccFog;
	@Shadow
	private boolean debugCamera;

	@Shadow
	protected abstract FloatBuffer updateColorBuffer(float par1, float par2, float par3, float par4);

	@Shadow
	private float renderDistance;

	@Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
	public void dolphinclient$noFog(int i, float tickDelta, CallbackInfo ci) {
		if (Minecraft.getInstance().world.dimension.isNatural() && DolphinClient.config().customSky.get()
			&& SkyboxManager.getInstance().hasSkyBoxes()) {
			this.renderDistance = (float) (this.renderDistance * 2 + Minecraft.getInstance().player.getCommandSourcePos().y);
			Entity entity = this.minecraft.getCamera();

			GL11.glFogfv(2918, this.updateColorBuffer(this.fogRed, this.fogGreen, this.fogBlue, 1.0F));
			GL11.glNormal3f(0.0F, -1.0F, 0.0F);
			GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
			Block block = Camera.getBlockInside(this.minecraft.world, entity, tickDelta);
			if (entity instanceof LivingEntity && ((LivingEntity) entity).hasStatusEffect(StatusEffect.BLINDNESS)) {
				float f = 5.0F;
				int j = ((LivingEntity) entity).getEffectInstance(StatusEffect.BLINDNESS).getDuration();
				if (j < 20) {
					f = 5.0F + (this.renderDistance - 5.0F) * (1.0F - (float) j / 20.0F);
				}

				GlStateManager.fogMode(9729);
				if (i == -1) {
					GlStateManager.fogStart(0.0F);
					GlStateManager.fogEnd(f * 0.8F);
				} else {
					GlStateManager.fogStart(f * 0.25F);
					GlStateManager.fogEnd(f);
				}

				if (GLContext.getCapabilities().GL_NV_fog_distance) {
					GL11.glFogi(34138, 34139);
				}
			} else if (this.thiccFog) {
				GlStateManager.fogMode(2048);
				GlStateManager.fogDensity(0.1F);
			} else if (block.getMaterial() == Material.WATER) {
				GlStateManager.fogMode(2048);
				if (entity instanceof LivingEntity
					&& ((LivingEntity) entity).hasStatusEffect(StatusEffect.WATER_BREATHING)) {
					GlStateManager.fogDensity(0.01F);
				} else {
					GlStateManager.fogDensity(0.1F - (float) EnchantmentHelper.getRespirationLevel(entity) * 0.03F);
				}
			} else if (block.getMaterial() == Material.LAVA) {
				GlStateManager.fogMode(2048);
				GlStateManager.fogDensity(2.0F);
			} else {
				float f = this.renderDistance;
				GlStateManager.fogMode(9729);
				GlStateManager.fogStart(f - 0.01F);
				GlStateManager.fogEnd(f);

				if (this.minecraft.world.dimension.isFogThick((int) entity.x, (int) entity.z)) {
					GlStateManager.fogStart(f * 0.05F);
					GlStateManager.fogEnd(Math.min(f, 192.0F) * 0.5F);
				}
			}

			GlStateManager.enableColorMaterial();
			GlStateManager.enableFog();
			GlStateManager.colorMaterial(1028, 4608);
			ci.cancel();
		}
	}

	@Inject(method = "getFov", at = @At(value = "RETURN"), cancellable = true)
	public void dolphinclient$setZoom(float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {

		if (debugCamera) {
			return;
		}

		Zoom.getInstance().update();

		float returnValue = cir.getReturnValue();

		if (!DolphinClient.config().dynamicFOV.get()) {
			Entity entity = this.minecraft.getCamera();
			float f = changingFov ? minecraft.options.fov : 70F;
			if (entity instanceof LivingEntity && ((LivingEntity) entity).getHealth() <= 0.0F) {
				float g = (float) ((LivingEntity) entity).deathTicks + tickDelta;
				f /= (1.0F - 500.0F / (g + 500.0F)) * 2.0F + 1.0F;
			}

			Block block = Camera.getBlockInside(this.minecraft.world, entity, tickDelta);
			if (block.getMaterial() == Material.WATER) {
				f = f * 60.0F / 70.0F;
			}
			returnValue = f;
		}

		returnValue = Zoom.getInstance().getFov(returnValue, tickDelta);

		cir.setReturnValue(returnValue);
	}

	@WrapOperation(method = "updateLightMap", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;gamma:F", opcode = Opcodes.GETFIELD))
	public float dolphinclient$setGamma(GameOptions instance, Operation<Float> original) {
		if (DolphinClient.config().fullBright.get())
			return 15F;
		return original.call(instance);
	}

	@Inject(method = "renderAxisIndicators", at = @At("HEAD"), cancellable = true)
	public void dolphinclient$customCrosshairF3(float tickDelta, CallbackInfo ci) {
		CrosshairHud hud = (CrosshairHud) HudManager.getInstance().get(CrosshairHud.ID);
		if (hud.isEnabled() && this.minecraft.options.debugEnabled && !this.minecraft.options.hideGui
			&& hud.overridesF3()) {
			ci.cancel();
		}
	}

	@Inject(method = "render(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/pipeline/RenderTarget;bindWrite(Z)V"))
	public void dolphinclient$worldMotionBlur(float tickDelta, long nanoTime, CallbackInfo ci) {
		MenuBlur.getInstance().updateBlur();
		dolphinclient$postRender(tickDelta, nanoTime, null);
	}

	@Inject(method = "render(FJ)V", at = @At("TAIL"))
	private void renderNotifications(float f, long l, CallbackInfo ci) {
		Notifications.getInstance().getToastManager().render(ClientRenderContextImpl.getInstance());
	}

	@Inject(method = "render(FJ)V", at = @At("TAIL"))
	public void dolphinclient$postRender(float tickDelta, long nanoTime, CallbackInfo ci) {
		if ((ci == null) == MotionBlur.getInstance().inGuis.get()) {
			return;
		}

		this.minecraft.profiler.push("Motion Blur");

		if (MotionBlur.getInstance().enabled.get() && GLX.usePostProcess) {
			MotionBlur blur = MotionBlur.getInstance();
			blur.onUpdate();
			blur.shader.process(tickDelta);
		}

		this.minecraft.profiler.pop();
	}

	@WrapOperation(method = "render(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;updateLocalPlayerCamera(FF)V"))
	public void dolphinclient$updateRotation(LocalClientPlayerEntity instance, float yaw, float pitch, Operation<Void> original) {
		Freelook freelook = Freelook.getInstance();

		if (freelook.consumeRotation(yaw, pitch) || Skyblock.getInstance().rotationLocked.get())
			return;

		original.call(instance, yaw, pitch);
	}

	@WrapOperation(method = "transformCamera", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;yaw:F", opcode = Opcodes.GETFIELD))
	public float dolphinclient$freelook$yaw(Entity instance, Operation<Float> original) {
		return Freelook.getInstance().yaw(original.call(instance));
	}

	@WrapOperation(method = "transformCamera", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;lastYaw:F", opcode = Opcodes.GETFIELD))
	public float dolphinclient$freelook$prevYaw(Entity instance, Operation<Float> original) {
		return Freelook.getInstance().yaw(original.call(instance));
	}

	@WrapOperation(method = "transformCamera", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;pitch:F", opcode = Opcodes.GETFIELD))
	public float dolphinclient$freelook$pitch(Entity instance, Operation<Float> original) {
		return Freelook.getInstance().pitch(original.call(instance));
	}

	@WrapOperation(method = "transformCamera", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;lastPitch:F", opcode = Opcodes.GETFIELD))
	public float dolphinclient$freelook$prevPitch(Entity instance, Operation<Float> original) {
		return Freelook.getInstance().pitch(original.call(instance));
	}

	@Inject(method = "render(FJ)V", at = @At("HEAD"), cancellable = true)
	private void dolphinclient$limitFpsOnLostFocus(float tickDelta, long nanoTime, CallbackInfo ci) {
		if (!UnfocusedFpsLimiter.getInstance().checkForRender()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
	private void dolphinclient$changeWeather(float tickDelta, CallbackInfo ci) {
		if (DolphinClient.config().noRain.get()) {
			ci.cancel();
		}
	}

	@Inject(method = "applyViewBobbing", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V"), cancellable = true)
	private void dolphinclient$minimalViewBob(float f, CallbackInfo ci, @Local(ordinal = 2) float h, @Local(ordinal = 3) float i, @Local(ordinal = 4) float j) {
		if (DolphinClient.config().minimalViewBob.get()) {
			h /= 2;
			i /= 2;
			j /= 2;
			GlStateManager.translatef(MathHelper.sin(h * (float) Math.PI) * i * 0.5F, -Math.abs(MathHelper.cos(h * (float) Math.PI) * i), 0.0F);
			GlStateManager.rotatef(MathHelper.sin(h * (float) Math.PI) * i * 3.0F, 0.0F, 0.0F, 1.0F);
			GlStateManager.rotatef(Math.abs(MathHelper.cos(h * (float) Math.PI - 0.2F) * i) * 5.0F, 1.0F, 0.0F, 0.0F);
			GlStateManager.rotatef(j, 1.0F, 0.0F, 0.0F);
			ci.cancel();
		}
	}

	@Inject(method = "applyHurtCam", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCamera()Lnet/minecraft/entity/Entity;", ordinal = 1), cancellable = true)
	private void dolphinclient$noHurtCam(float f, CallbackInfo ci) {
		if (DolphinClient.config().noHurtCam.get()) {
			ci.cancel();
		}
	}
}
