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

package io.github.dolphinclient.bridge.mixin;

import java.util.*;
import java.util.stream.Collectors;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ListenableFuture;
import io.github.dolphinclient.bridge.ClientGameOptions;
import io.github.dolphinclient.bridge.MinecraftClientBridge;
import io.github.dolphinclient.bridge.ClientPlayerListEntry;
import io.github.dolphinclient.bridge.ClientSession;
import io.github.dolphinclient.bridge.entity.ClientEntity;
import io.github.dolphinclient.bridge.entity.ClientPlayer;
import io.github.dolphinclient.bridge.render.ClientFont;
import io.github.dolphinclient.bridge.resource.ClientResourceManager;
import io.github.dolphinclient.bridge.util.ClientText;
import io.github.dolphinclient.bridge.world.WorldBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.Session;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.manager.ResourceManager;

import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin implements MinecraftClientBridge {
	@Shadow
	public TextRenderer textRenderer;

	@Shadow
	public LocalClientPlayerEntity player;

	@Shadow
	public net.minecraft.client.world.ClientWorld world;

	@Shadow
	public GameOptions options;

	@Shadow
	@Final
	private Session session;

	@Shadow
	public abstract ServerListEntry getCurrentServerEntry();

	@Shadow
	public GameGui gui;

	@Shadow
	public Screen screen;

	@Shadow
	public abstract ResourceManager getResourceManager();

	@Shadow
	public WorldRenderer worldRenderer;

	@Shadow
	public ParticleManager particleManager;

	@Shadow
	private Entity camera;

	@Shadow
	public abstract boolean isSingleplayer();

	@Shadow
	private String startupServerAddress;

	@Shadow
	public abstract ListenableFuture<Object> executeTask(Runnable par1);

	@Override
	public @Nullable ClientPlayer br$getPlayer() {
		return player;
	}

	@Override
	public WorldBridge br$getWorld() {
		return world;
	}

	@Override
	public ClientFont br$getFont() {
		return textRenderer;
	}

	@Override

	public ClientGameOptions br$getGameOptions() {
		return options;
	}

	@Override
	public ClientSession br$getSession() {
		return new ClientSession(session.getUsername(), session.getUuid(), session.getAccessToken());
	}

	@Override
	public boolean br$isLocalServer() {
		return isSingleplayer();
	}

	@Override
	public String br$getServerAddress() {
		return Optional.ofNullable(getCurrentServerEntry())
			.map(x -> x.ip)
			.orElse(startupServerAddress);
	}

	@Override
	public String br$getServerName() {
		return Optional.ofNullable(getCurrentServerEntry())
			.map(x -> x.name)
			.orElse(null);
	}

	@Override
	public Collection<? extends ClientPlayerListEntry> br$getOnlinePlayers() {
		return player == null ? List.of()
			: Collections.unmodifiableCollection(player.networkHandler.getOnlinePlayers());
	}

	@Override
	public Optional<ClientPlayerListEntry> br$getOnlinePlayer(UUID uuid) {
		return player == null ? Optional.empty()
			: Optional.ofNullable(player.networkHandler.getOnlinePlayer(uuid));
	}

	@Override
	public Optional<ClientPlayerListEntry> br$getOnlinePlayer(String name) {
		return player == null ? Optional.empty()
			: Optional.ofNullable(player.networkHandler.getOnlinePlayer(name));
	}

	@Override
	public void br$sendToClient(ClientText msg) {
		gui.getChat().addMessage((Text) msg);
	}

	@Override
	public void br$sendToServer(String msg) {
		player.sendChat(msg);
	}

	@Override
	public void br$reinitScreen() {
		if (screen != null) {
			screen.init((Minecraft) (Object) this, screen.width, screen.height);
		}
	}

	@Override
	public ClientResourceManager br$getResourceManager() {
		return getResourceManager();
	}

	@Override
	public Object br$getScreen() {
		return screen;
	}

	@Override
	public void br$notifyLevelRenderer() {
		worldRenderer.onViewChanged();
	}

	@Override
	public ClientEntity br$getCameraEntity() {
		return camera;
	}

	@Override
	public List<String> br$getSidebar() {
		List<String> lines = new ArrayList<>();
		Minecraft client = Minecraft.getInstance();
		if (client.world == null)
			return lines;

		Scoreboard scoreboard = client.world.getScoreboard();
		if (scoreboard == null)
			return lines;
		ScoreboardObjective sidebar = scoreboard.getDisplayObjective(1);
		if (sidebar == null)
			return lines;

		Collection<ScoreboardScore> scores = scoreboard.getScores(sidebar);
		List<ScoreboardScore> list = scores.stream().filter(
				input -> input != null && input.getOwner() != null && !input.getOwner().startsWith("#"))
			.collect(Collectors.toList());

		if (list.size() > 15) {
			scores = Lists.newArrayList(Iterables.skip(list, scores.size() - 15));
		} else {
			scores = list;
		}

		for (ScoreboardScore score : scores) {
			Team team = scoreboard.getTeamOfMember(score.getOwner());
			if (team == null)
				return lines;
			String text = team.getPrefix() + team.getSuffix();
			if (!text.trim().isEmpty())
				lines.add(text);
		}

		lines.add(sidebar.getDisplayName());
		Collections.reverse(lines);

		return lines;
	}

	@Override
	public String br$getChunkDebugInfo() {
		return worldRenderer != null ? worldRenderer.getChunkDebugInfo() : "";
	}

	@Override
	public String br$getEntityDebugInfo() {
		return worldRenderer != null ? worldRenderer.getEntityDebugInfo() : "";
	}

	@Override
	public String br$getParticleDebugInfo() {
		return particleManager != null ? "P: " + particleManager.getDebugInfo() : "";
	}
}
