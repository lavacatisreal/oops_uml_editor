package model;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

public abstract class BasicObject extends UMLObject implements Resizable, LinkEndpoint {
	private Port[] ports;

	public BasicObject(int x, int y, int width, int height) {
		super(x, y, width, height);
		updatePorts();
	}

	public abstract void draw(Graphics g);
	public abstract boolean contains(int x, int y);
	public abstract Rectangle getBounds();
	@Override
	public abstract void updatePorts();

	@Override
	public boolean isLabelEditable() {
		return true;
	}

	public Point[] getPorts() {
		Point[] positions = new Point[ports.length];
		for (int i = 0; i < ports.length; i++) {
			positions[i] = ports[i].getPosition();
		}
		return positions;
	}

	public Port getPort(int index) {
		return ports[index];
	}

	public int getPortCount() {
		return ports.length;
	}

	protected void setPorts(Port[] ports) {
		this.ports = ports;
	}

	public int getPortAt(int x, int y) {
		for (Port port : ports) {
			if (port.contains(x, y)) {
				return port.getIndex();
			}
		}
		return -1;
	}

	@Override
	public void drawPorts(Graphics g) {
		Color original = g.getColor();
		for (Port port : ports) {
			port.draw(g);
		}
		g.setColor(original);
	}

	protected void drawCenteredLabel(Graphics g) {
		String label = getLabelName();
		if (label == null || label.isEmpty()) return;

		FontMetrics fm = g.getFontMetrics();
		int textWidth = fm.stringWidth(label);
		int textHeight = fm.getHeight();
		int centerX = getX() + getWidth() / 2;
		int centerY = getY() + getHeight() / 2;

		Color original = g.getColor();
		g.setColor(Color.BLACK);
		g.drawString(label, centerX - textWidth / 2, centerY - textHeight / 2 + fm.getAscent());
		g.setColor(original);
	}

	public void resizeByAnchor(int anchorX, int anchorY, int mouseX, int mouseY, int portIndex) {
		final int MIN_SIZE = 20;

		boolean movesX = affectsHorizontal(portIndex);
		boolean movesY = affectsVertical(portIndex);

		int newX = getX(), newY = getY();
		int newW = getWidth(), newH = getHeight();

		if (movesX) {
			newW = Math.abs(mouseX - anchorX);
			if (newW < MIN_SIZE) {
				newW = MIN_SIZE;
				newX = (anchorX < mouseX) ? anchorX : anchorX - MIN_SIZE;
			} else {
				newX = Math.min(anchorX, mouseX);
			}
		}

		if (movesY) {
			newH = Math.abs(mouseY - anchorY);
			if (newH < MIN_SIZE) {
				newH = MIN_SIZE;
				newY = (anchorY < mouseY) ? anchorY : anchorY - MIN_SIZE;
			} else {
				newY = Math.min(anchorY, mouseY);
			}
		}

		setX(newX);
		setY(newY);
		setWidth(newW);
		setHeight(newH);
		updatePorts();
	}

	@Override
	public int getAnchorIndex(int portIndex) {
		return (portIndex + getPortCount() / 2) % getPortCount();
	}

	@Override
	protected void onMoved() {
		updatePorts();
	}

	protected abstract boolean affectsHorizontal(int portIndex);

	protected abstract boolean affectsVertical(int portIndex);
}
