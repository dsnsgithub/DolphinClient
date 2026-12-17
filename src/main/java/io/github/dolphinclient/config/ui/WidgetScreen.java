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

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public abstract class WidgetScreen extends Screen {
	@Getter private final String title;
	private final List<Element> children = new ArrayList<>();
	private final List<Element> drawables = new ArrayList<>();
	private Element focused;
	private boolean dragging;
	private int lastX;
	private int lastY;

	protected WidgetScreen(String title) {
		this.title = title;
	}

	@Override
	public void init(Minecraft client, int width, int height) {
		children.clear();
		drawables.clear();
		focused = null;
		dragging = false;
		super.init(client, width, height);
	}

	protected final <T extends Element> T addDrawable(T element) {
		drawables.add(element);
		return element;
	}

	protected final <T extends Element> T addDrawableChild(T element) {
		children.add(element);
		return addDrawable(element);
	}

	@Override
	public void render(int mouseX, int mouseY, float delta) {
		renderBackground();
		for (var element : drawables) element.render(mouseX, mouseY, delta);
	}

	@Override
	protected void mouseClicked(int x, int y, int button) {
		if (focused != null) focused.setFocused(false);
		focused = null;
		dragging = false;
		lastX = x;
		lastY = y;
		for (var element : List.copyOf(children)) {
			if (element.mouseClicked(x, y, button)) {
				focused = element;
				element.setFocused(true);
				dragging = true;
				break;
			}
		}
	}

	@Override
	protected void mouseDragged(int x, int y, int button, long time) {
		if (focused != null && dragging) focused.mouseDragged(x, y, button, x - lastX, y - lastY);
		lastX = x;
		lastY = y;
	}

	@Override
	protected void mouseReleased(int x, int y, int button) {
		if (focused != null && dragging) focused.mouseReleased(x, y, button);
		dragging = false;
	}

	@Override
	public void handleMouse() {
		super.handleMouse();
		int scroll = Integer.signum(Mouse.getEventDWheel());
		if (scroll == 0 || minecraft.screen != this) return;
		int x = Mouse.getEventX() * width / minecraft.width;
		int y = height - Mouse.getEventY() * height / minecraft.height - 1;
		for (var element : children) {
			if (element.mouseScrolled(x, y, 0, scroll)) break;
		}
	}

	@Override
	protected void keyPressed(char character, int keyCode) {
		if (keyPressed(keyCode, 0, 0)) return;
		if (keyCode == Keyboard.KEY_ESCAPE) {
			closeScreen();
		} else if (focused != null) {
			focused.keyPressed(character, keyCode);
		}
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	@Override
	public void tick() {
		if (focused != null) focused.tick();
	}

	public void closeScreen() {
		minecraft.openScreen(null);
	}

	public final void clearAndInit() {
		init(minecraft, width, height);
	}
}
