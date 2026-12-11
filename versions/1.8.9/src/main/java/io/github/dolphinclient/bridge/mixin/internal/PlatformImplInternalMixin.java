/*
 * Copyright © 2025 moehreag <moehreag@gmail.com> & Contributors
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

package io.github.dolphinclient.bridge.mixin.internal;

import java.util.Objects;

import io.github.dolphinclient.DolphinClientCommon;
import io.github.dolphinclient.config.options.GraphicsOption;
import io.github.dolphinclient.bridge.MinecraftClientBridge;
import io.github.dolphinclient.bridge.ClientPlayerListEntry;
import io.github.dolphinclient.bridge.entity.effect.ClientStatusEffect;
import io.github.dolphinclient.bridge.entity.effect.ClientStatusEffectInstance;
import io.github.dolphinclient.bridge.impl.ClientKeyImpl;
import io.github.dolphinclient.bridge.impl.ClientSpriteImpl;
import io.github.dolphinclient.bridge.impl.Bridge;
import io.github.dolphinclient.bridge.internal.PlatformImplInternal;
import io.github.dolphinclient.bridge.item.ClientItem;
import io.github.dolphinclient.bridge.item.ClientItemStack;
import io.github.dolphinclient.bridge.item.ClientItems;
import io.github.dolphinclient.bridge.key.ClientKey;
import io.github.dolphinclient.bridge.key.ClientKeybinding;
import io.github.dolphinclient.bridge.key.ClientKeys;
import io.github.dolphinclient.bridge.render.ClientSprite;
import io.github.dolphinclient.bridge.render.ClientWindow;
import io.github.dolphinclient.bridge.scores.ClientTeam;
import io.github.dolphinclient.bridge.util.ClientIdentifier;
import io.github.dolphinclient.bridge.util.ClientProfiler;
import io.github.dolphinclient.bridge.util.ClientText;
import io.github.dolphinclient.util.Util;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@SuppressWarnings("OverwriteModifiers")
@Mixin(value = PlatformImplInternal.class, remap = false)
public abstract class PlatformImplInternalMixin {
	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static @Nullable ClientWindow getWindow() {
		return Util.getWindow();
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static MinecraftClientBridge getMinecraftClientInstance() {
		return Minecraft.getInstance();
	}

	/**
	 * @author moehreag
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientProfiler getProfiler() {
		return Minecraft.getInstance().profiler;
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static String getTranslatedString(String nameKey, Object[] args) {
		return I18n.translate(nameKey, args);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static long getMeasuringTimeMs() {
		return Minecraft.getTime();
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static int getCurrentFps() {
		return Minecraft.getCurrentFps();
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientKeybinding createKeyBinding(ClientKey defaultKey, String name) {
		final var id = ((ClientKeyImpl) Objects.requireNonNullElse(defaultKey, ClientKeys.KEY_UNKNOWN)).id();
		final var binding = new KeyBinding(name, id, DolphinClientCommon.KEY_CATEGORY);
		Bridge.addKeybind(binding);
		return binding;
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientIdentifier createIdentifier(String ns, String path) {
		return new Identifier(ns, path);
	}

	/**
	 * @author moehreag
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientIdentifier parseIdentifier(String id) {
		return new Identifier(id);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientStatusEffectInstance createStatusEffectInstance(ClientStatusEffect effect, int duration) {
		return new StatusEffectInstance(((StatusEffect) effect).getId(), duration);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientItemStack createItemStack(ClientItem item, int count) {
		if (count == 0 || item == ClientItems.AIR) {
			return new ItemStack(Item.byBlock(Blocks.STONE), 0);
		}

		return new ItemStack((Item) item, count);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientSprite createTexture(GraphicsOption option) {
		return new ClientSpriteImpl.Config(option);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientText.Mutable createLiteral(String text) {
		return new LiteralText(text);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static ClientText.Mutable createTranslatable(String key, Object... args) {
		return new TranslatableText(key, args);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static int tickCount() {
		return Minecraft.getInstance().gui.getTicks();
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static String stripText(String text) {
		return Formatting.strip(text);
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static String getTabNameFor(ClientPlayerListEntry player) {
		// Inlined PlayerTabOverlay#getDisplayName to avoid StackOverflowError due to mixin
		var p = (PlayerInfo) player;
		var displayName = p.getDisplayName();
		return displayName != null ? displayName.getFormattedString() : Team.getMemberDisplayName(p.getTeam(), p.getProfile().getName());
	}

	/**
	 * @author Flowey
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static void setTabListHeader(ClientText text) {
		Minecraft.getInstance().gui.getPlayerTabOverlay().setHeader((Text) text);
	}

	/**
	 * @author moehreag
	 * @reason Implement bridge platform.
	 */
	@Overwrite
	public static String getTeamMemberDisplayName(ClientTeam team, String s) {
		return Team.getMemberDisplayName((AbstractTeam) team, s);
	}
}
