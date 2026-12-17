/*
 * Copyright © 2025 moehreag <moehreag@gmail.com> & Contributors
 *
 * This file is part of AxolotlClient.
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

package io.github.dolphinclient.bridge;


import java.util.Objects;

import io.github.dolphinclient.DolphinClientCommon;
import io.github.dolphinclient.config.options.GraphicsOption;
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

public final class PlatformImplInternal {
	public static @Nullable ClientWindow getWindow() {
		return Util.getWindow();
	}

	public static MinecraftClientBridge getMinecraftClientInstance() {
		return Minecraft.getInstance();
	}

	public static ClientProfiler getProfiler() {
		return Minecraft.getInstance().profiler;
	}

	public static String getTranslatedString(String nameKey, Object[] args) {
		return I18n.translate(nameKey, args);
	}

	public static long getMeasuringTimeMs() {
		return Minecraft.getTime();
	}

	public static int getCurrentFps() {
		return Minecraft.getCurrentFps();
	}

	public static ClientKeybinding createKeyBinding(ClientKey defaultKey, String name) {
		final var id = ((ClientKeyImpl) Objects.requireNonNullElse(defaultKey, ClientKeys.KEY_UNKNOWN)).id();
		final var binding = new KeyBinding(name, id, DolphinClientCommon.KEY_CATEGORY);
		Bridge.addKeybind(binding);
		return binding;
	}

	public static ClientIdentifier createIdentifier(String ns, String path) {
		return new Identifier(ns, path);
	}

	public static ClientIdentifier parseIdentifier(String id) {
		return new Identifier(id);
	}

	public static ClientStatusEffectInstance createStatusEffectInstance(ClientStatusEffect effect, int duration) {
		return new StatusEffectInstance(((StatusEffect) effect).getId(), duration);
	}

	public static ClientItemStack createItemStack(ClientItem item, int count) {
		if (count == 0 || item == ClientItems.AIR) {
			return new ItemStack(Item.byBlock(Blocks.STONE), 0);
		}

		return new ItemStack((Item) item, count);
	}

	public static ClientSprite createTexture(GraphicsOption option) {
		return new ClientSpriteImpl.Config(option);
	}

	public static ClientText.Mutable createLiteral(String text) {
		return new LiteralText(text);
	}

	public static ClientText.Mutable createTranslatable(String key, Object... args) {
		return new TranslatableText(key, args);
	}

	public static int tickCount() {
		return Minecraft.getInstance().gui.getTicks();
	}

	public static String stripText(String text) {
		return Formatting.strip(text);
	}

	public static String getTabNameFor(ClientPlayerListEntry player) {
		// Inlined PlayerTabOverlay#getDisplayName to avoid StackOverflowError due to mixin
		var p = (PlayerInfo) player;
		var displayName = p.getDisplayName();
		return displayName != null ? displayName.getFormattedString() : Team.getMemberDisplayName(p.getTeam(), p.getProfile().getName());
	}

	public static void setTabListHeader(ClientText text) {
		Minecraft.getInstance().gui.getPlayerTabOverlay().setHeader((Text) text);
	}

	public static String getTeamMemberDisplayName(ClientTeam team, String s) {
		return Team.getMemberDisplayName((AbstractTeam) team, s);
	}
	public static ClientText.Mutable createEmpty() {
		return createLiteral("");
	}
}
