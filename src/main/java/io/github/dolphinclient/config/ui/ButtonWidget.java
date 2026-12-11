/*
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient.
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

package io.github.dolphinclient.config.ui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.system.SoundManager;

public class ButtonWidget extends ClickableWidget {
	private final net.minecraft.client.gui.widget.ButtonWidget vanilla;
	private final Consumer<ButtonWidget> action;

	public ButtonWidget(int x, int y, int width, int height, String label, Consumer<ButtonWidget> action) {
		super(x, y, width, height, label);
		this.action = action;
		vanilla = new net.minecraft.client.gui.widget.ButtonWidget(0, x, y, width, height, label);
	}

	@Override
	protected void drawWidget(int mouseX, int mouseY, float delta) {
		vanilla.x = x;
		vanilla.y = y;
		vanilla.setWidth(width);
		vanilla.message = message;
		vanilla.active = active;
		vanilla.render(Minecraft.getInstance(), mouseX, mouseY);
	}

	@Override
	public void onClick(double x, double y) {
		action.accept(this);
	}

	@Override
	protected void playDownSound(SoundManager sounds) {
		vanilla.playClickSound(sounds);
	}
}
