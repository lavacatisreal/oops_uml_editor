package model.link;

import java.awt.Graphics;

import model.LinkEndpoint;

public class CompositionLink extends LinkObject {

	public CompositionLink(LinkEndpoint sourceObject, int sourcePortIndex, 
			LinkEndpoint targetObject, int targetPortIndex) {
		super(sourceObject, sourcePortIndex, targetObject, targetPortIndex);
	}

	@Override
	protected void drawArrow(Graphics g, int x1, int y1, int x2, int y2, 
			int leftX, int leftY, int rightX, int rightY) {
		// 重新計算連線方向角，用於定位菱形底部頂點
		double angle = Math.atan2(y2 - y1, x2 - x1);
		int arrowLen = 15;
		// 菱形底部頂點：從終點沿連線反方向退 arrowLen*2（= 30px）
		int baseX = (int)(x2 - arrowLen*2*Math.cos(angle)); 
		int baseY = (int)(y2 - arrowLen*2*Math.sin(angle)); 
		int[] xs = {x2, leftX, baseX, rightX};
		int[] ys = {y2, leftY, baseY, rightY};
		// 填滿四邊形，形成實心菱形
 		g.fillPolygon(xs, ys, 4);
		
	}
	
}
