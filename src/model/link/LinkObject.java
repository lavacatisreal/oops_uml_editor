package model.link;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.geom.Line2D;

import model.BasicObject;
import model.LinkEndpoint;
import model.Port;
import model.UMLObject;

public abstract class LinkObject extends UMLObject {
	private LinkEndpoint sourceObject;
	private int sourcePortIndex;
	private LinkEndpoint targetObject;
	private int targetPortIndex;

	public LinkObject(LinkEndpoint sourceObject, int sourcePortIndex,
			LinkEndpoint targetObject, int targetPortIndex) {
		super(0, 0, 0, 0);
		this.sourceObject = sourceObject;
		this.sourcePortIndex = sourcePortIndex;
		this.targetObject = targetObject;
		this.targetPortIndex = targetPortIndex;
	}

	protected abstract void drawArrow(Graphics g, int x1, int y1, int x2, int y2, int leftX, int leftY, int rightX, int rightY);

	public LinkEndpoint getSourceEndpoint() { return sourceObject; }
	public BasicObject getSourceObject() { return (BasicObject) sourceObject; }
	public int getSourcePortIndex() { return sourcePortIndex; }
	public LinkEndpoint getTargetEndpoint() { return targetObject; }
	public BasicObject getTargetObject() { return (BasicObject) targetObject; }
	public int getTargetPortIndex() { return targetPortIndex; }

	@Override
	public boolean isLink() {
		return true;
	}

	@Override
	public void draw(Graphics g) {
		Port sourcePort = sourceObject.getPort(sourcePortIndex);
		Port targetPort = targetObject.getPort(targetPortIndex);
		int x1 = sourcePort.getX(), y1 = sourcePort.getY();
		int x2 = targetPort.getX(), y2 = targetPort.getY();

		double angle = Math.atan2(y2 - y1, x2 - x1);
		int arrowLen = 15;
		int leftX = (int) (x2 - arrowLen * Math.cos(angle - Math.PI / 6));
		int leftY = (int) (y2 - arrowLen * Math.sin(angle - Math.PI / 6));
		int rightX = (int) (x2 - arrowLen * Math.cos(angle + Math.PI / 6));
		int rightY = (int) (y2 - arrowLen * Math.sin(angle + Math.PI / 6));

		g.drawLine(x1, y1, x2, y2);
		drawArrow(g, x1, y1, x2, y2, leftX, leftY, rightX, rightY);
	}

	@Override
	public boolean contains(int x, int y) {
		Port sourcePort = sourceObject.getPort(sourcePortIndex);
		Port targetPort = targetObject.getPort(targetPortIndex);
		int x1 = sourcePort.getX();
		int y1 = sourcePort.getY();
		int x2 = targetPort.getX();
		int y2 = targetPort.getY();

		return Line2D.ptSegDist(x1, y1, x2, y2, x, y) <= 5.0;
	}

	@Override
	public Rectangle getBounds() {
		Port sourcePort = sourceObject.getPort(sourcePortIndex);
		Port targetPort = targetObject.getPort(targetPortIndex);
		int x1 = sourcePort.getX();
		int y1 = sourcePort.getY();
		int x2 = targetPort.getX();
		int y2 = targetPort.getY();
		return new Rectangle(Math.min(x1, x2), Math.min(y1, y2), Math.abs(x2 - x1), Math.abs(y2 - y1));
	}
}
