package model.link;

import java.awt.Graphics;

import model.LinkEndpoint;

public class GeneralizationLink extends LinkObject {
	public GeneralizationLink(LinkEndpoint sourceObject, int sourcePortIndex, 
			LinkEndpoint targetObject, int targetPortIndex) {
		super(sourceObject, sourcePortIndex, targetObject, targetPortIndex);
		
	}

	@Override
	protected void drawArrow(Graphics g, int x1, int y1, int x2, int y2, 
			int leftX, int leftY, int rightX, int rightY) {
		int[] xs = {x2, leftX, rightX};
		int[] ys = {y2, leftY, rightY};
		// 繪製空心三角形（不填色）
		g.drawPolygon(xs, ys, 3);
	}
}
