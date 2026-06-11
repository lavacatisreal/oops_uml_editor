package model.link;

import java.awt.Graphics;

import model.LinkEndpoint;

public class AssociationLink extends LinkObject {
	
	public AssociationLink(LinkEndpoint sourceObject, int sourcePortIndex,
			LinkEndpoint targetObject, int targetPortIndex) {
		super(sourceObject, sourcePortIndex, targetObject, targetPortIndex);
	}
	
	@Override
	protected void drawArrow(Graphics g, int x1, int y1, int x2, int y2, 
			int leftX, int leftY, int rightX, int rightY) {
		g.drawLine(x2, y2, leftX, leftY);
		g.drawLine(x2, y2, rightX, rightY);
	}
}
