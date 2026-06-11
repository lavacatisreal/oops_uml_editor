package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public abstract class UMLObject {
	private int x, y, width, height, depth;
	private boolean selected;
	private boolean hovered;
	private String labelName;
	private Color fillColor;

	public UMLObject(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.depth = 0;
		this.selected = false;
		this.hovered = false;
		this.labelName = "";
		this.fillColor = new Color(173, 216, 230); // light blue
	}

	public abstract void draw(Graphics g);
	public abstract boolean contains(int x, int y);
	public abstract Rectangle getBounds();

	public boolean isLink() {
		return false;
	}

	public boolean isGroup() {
		return false;
	}

	public boolean isLabelEditable() {
		return false;
	}

	public void drawPorts(Graphics g) {}

	public void move(int dx, int dy) {
		setX(dx + getX());
		setY(dy + getY());
		onMoved();
	}

	protected void onMoved() {}

	public int getX() { return x; }
	public int getY() { return y; }
	public int getWidth() { return width; }
	public int getHeight() { return height; }
	public int getDepth() { return depth; }
	public boolean isSelected() { return selected; }
	public boolean isHovered() { return hovered; }
	public String getLabelName() { return labelName; }
	public Color getFillColor() { return fillColor; }

	public void setX(int x) { this.x = x; }
	public void setY(int y) { this.y = y; }
	public void setWidth(int width) { this.width = width; }
	public void setHeight(int height) { this.height = height; }
	public void setDepth(int depth) { this.depth = depth; }
	public void setSelected(boolean selected) { this.selected = selected; }
	public void setHovered(boolean hovered) { this.hovered = hovered; }
	public void setLabelName(String labelName) { this.labelName = labelName; }
	public void setFillColor(Color fillColor) { this.fillColor = fillColor; }
}
