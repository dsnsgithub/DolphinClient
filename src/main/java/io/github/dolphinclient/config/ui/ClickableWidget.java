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

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.sound.system.SoundManager;

@Getter
@Setter
public class ClickableWidget extends GuiElement implements Element {
	protected int x, y, width, height;
	protected String message;
	protected boolean hovered;
	public boolean active = true;

	protected ClickableWidget(int x, int y, int width, int height, String message) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.message = message;
	}

	public void setPosition(int x, int y) {
		setX(x);
		setY(y);
	}

	@Override
	public void render(int mouseX, int mouseY, float delta) {
		hovered = isMouseOver(mouseX, mouseY);
		drawWidget(mouseX, mouseY, delta);
	}

	protected void drawWidget(int mouseX, int mouseY, float delta) {}

	public boolean isMouseOver(double mouseX, double mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!active || button != 0 || !isMouseOver(mouseX, mouseY)) return false;
		playDownSound(Minecraft.getInstance().getSoundManager());
		onClick(mouseX, mouseY);
		return true;
	}

	@Override
	public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
		if (button != 0) return false;
		onDrag(x, y, dx, dy);
		return true;
	}

	@Override
	public boolean mouseReleased(double x, double y, int button) {
		if (button != 0) return false;
		onRelease(x, y);
		return true;
	}

	public void onClick(double x, double y) {}
	public void onRelease(double x, double y) {}
	protected void onDrag(double x, double y, double dx, double dy) {}
	protected void playDownSound(SoundManager sounds) {}
}
