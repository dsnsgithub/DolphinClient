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

import io.github.dolphinclient.util.DrawUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;

public abstract class ElementListWidget<E extends ElementListWidget.Entry<E>> extends GuiElement implements Element {
	protected final Minecraft client;
	protected final int width, top, bottom;
	private final int rowHeight;
	private final List<E> entries = new ArrayList<>();
	private Element focused;
	private double scroll;
	private boolean draggingScrollbar;

	protected ElementListWidget(Minecraft client, int width, int height, int top, int bottom, int rowHeight) {
		this.client = client;
		this.width = width;
		this.top = top;
		this.bottom = bottom;
		this.rowHeight = rowHeight;
	}

	public List<E> children() {
		return entries;
	}

	protected void addEntry(E entry) {
		entries.add(entry);
	}

	protected void clearEntries() {
		setFocused(false);
		entries.clear();
		scroll = 0;
	}

	protected void removeEntry(E entry) {
		setFocused(false);
		entries.remove(entry);
		setScrollAmount(scroll);
	}

	protected void centerScrollOn(E entry) {
		setScrollAmount(entries.indexOf(entry) * rowHeight - (bottom - top - rowHeight) / 2.0);
	}

	public int getMaxPosition() {
		return entries.size() * rowHeight;
	}

	public int getMaxScroll() {
		return Math.max(0, getMaxPosition() - (bottom - top - 4));
	}

	public double getScrollAmount() {
		return scroll;
	}

	public void setScrollAmount(double scroll) {
		this.scroll = Math.max(0, Math.min(getMaxScroll(), scroll));
	}

	public int getRowWidth() {
		return Math.min(220, width - 24);
	}

	protected int getRowLeft() {
		return (width - getRowWidth()) / 2;
	}

	protected int getRowRight() {
		return getRowLeft() + getRowWidth();
	}

	protected int getScrollbarPositionX() {
		return getRowRight() + 6;
	}

	private int rowY(int index) {
		return top + 4 + index * rowHeight - (int) scroll;
	}

	@Override
	public void render(int mouseX, int mouseY, float delta) {
		setScrollAmount(scroll);
		DrawUtil.enableScissor(0, top, width, bottom);
		try {
			for (int index = (int) scroll / rowHeight; index < entries.size(); index++) {
				int y = rowY(index);
				if (y >= bottom) break;
				entries.get(index).render(index, y, getRowLeft(), getRowWidth(), rowHeight - 4, mouseX,
					inList(mouseY) ? mouseY : -1, mouseY >= y && mouseY < y + rowHeight && inList(mouseY), delta);
			}
		} finally {
			DrawUtil.disableScissor();
		}
		if (getMaxScroll() > 0) {
			int x = getScrollbarPositionX();
			int thumb = Math.max(12, (bottom - top) * (bottom - top) / getMaxPosition());
			int y = top + (int) ((bottom - top - thumb) * scroll / getMaxScroll());
			fill(x, top, x + 6, bottom, 0xFF202020);
			fill(x, y, x + 6, y + thumb, 0xFF909090);
		}
	}

	private boolean inList(double mouseY) {
		return mouseY >= top && mouseY < bottom;
	}

	@Override
	public boolean mouseClicked(double x, double y, int button) {
		setFocused(false);
		if (!inList(y)) return false;
		int scrollbar = getScrollbarPositionX();
		if (button == 0 && x >= scrollbar && x < scrollbar + 6 && getMaxScroll() > 0) {
			draggingScrollbar = true;
			scrollTo(y);
			return true;
		}
		int offset = (int) y - rowY(0);
		int index = offset / rowHeight;
		if (offset < 0 || index >= entries.size()) return false;
		for (var child : entries.get(index).children()) {
			if (child.mouseClicked(x, y, button)) {
				focused = child;
				focused.setFocused(true);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
		if (draggingScrollbar) {
			scrollTo(y);
			return true;
		}
		return focused != null && focused.mouseDragged(x, y, button, dx, dy);
	}

	private void scrollTo(double y) {
		setScrollAmount((y - top) / (bottom - top) * getMaxScroll());
	}

	@Override
	public boolean mouseReleased(double x, double y, int button) {
		draggingScrollbar = false;
		return focused != null && focused.mouseReleased(x, y, button);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		if (!inList(y)) return false;
		setScrollAmount(scroll - dy * rowHeight);
		return true;
	}

	@Override
	public boolean keyPressed(char c, int code) {
		return focused != null && focused.keyPressed(c, code);
	}

	@Override
	public void setFocused(boolean focus) {
		if (!focus && focused != null) {
			focused.setFocused(false);
			focused = null;
		}
	}

	@Override
	public void tick() {
		if (focused != null) focused.tick();
	}

	public abstract static class Entry<E extends Entry<E>> {
		public abstract void render(int index, int top, int left, int width, int height,
									int mouseX, int mouseY, boolean hovered, float delta);
		public abstract List<? extends Element> children();
	}
}
