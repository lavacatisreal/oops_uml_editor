package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class RectangleObject extends BasicObject {

	public RectangleObject(int x, int y, int width, int height) {
		super(x, y, width, height);
	}

	@Override
	public void updatePorts() {
		int x = getX(), y = getY(), w = getWidth(), h = getHeight();
		setPorts(new Port[] {
				new Port(0, x, y),
				new Port(1, x, y + h / 2),
				new Port(2, x, y + h),
				new Port(3, x + w / 2, y + h),
				new Port(4, x + w, y + h),
				new Port(5, x + w, y + h / 2),
				new Port(6, x + w, y),
				new Port(7, x + w / 2, y)
		});
	}

	@Override
	public void draw(Graphics g) {
		g.setColor(getFillColor());
		g.fillRect(getX(), getY(), getWidth(), getHeight());

		g.setColor(Color.BLACK);
		g.drawRect(getX(), getY(), getWidth(), getHeight());
		drawCenteredLabel(g);
	}

	@Override
	public boolean contains(int x, int y) {
		return getBounds().contains(x, y);
	}

	@Override
	public Rectangle getBounds() {
		return new Rectangle(getX(), getY(), getWidth(), getHeight());
	}

	@Override
	protected boolean affectsHorizontal(int portIndex) {
		return portIndex != 3 && portIndex != 7;
	}

	@Override
	protected boolean affectsVertical(int portIndex) {
		return portIndex != 1 && portIndex != 5;
	}
}
