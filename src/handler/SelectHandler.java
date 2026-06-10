package handler;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import model.BasicObject;
import model.UMLModel;
import model.UMLModel.PortHit;
import model.UMLObject;
import view.CanvasPanel;

public class SelectHandler implements Handler {
	private UMLModel model;
	private UMLObject selected;
	private UMLObject hovered;
	private CanvasPanel canvasPanel;
	private int pressX, pressY;
	private int lastX, lastY;
	private boolean draggingSelection;
	private Rectangle selectionRect;
	private boolean resizing;
	private BasicObject resizeTarget;
	private int resizePortIndex;
	private int anchorX, anchorY;

	public SelectHandler(UMLModel model, CanvasPanel canvasPanel) {
		this.model = model;
		this.canvasPanel = canvasPanel;
	}

	public boolean isResizing() {
		return resizing;
	}

	public UMLObject getResizeTarget() {
		return resizeTarget;
	}

	public Rectangle getSelectionRect() {
		return selectionRect;
	}

	@Override
	public void mousePressed(MouseEvent e) {
		int x = e.getX(), y = e.getY();
		pressX = x;
		pressY = y;
		lastX = x;
		lastY = y;
		draggingSelection = false;
		resizing = false;
		selectionRect = null;

		PortHit portHit = model.findTopPortAt(x, y);
		if (portHit != null) {
			resizeTarget = portHit.getObject();
			resizePortIndex = portHit.getPortIndex();
			resizing = true;

			Point[] ports = resizeTarget.getPorts();
			int oppositeIndex = (resizePortIndex + ports.length / 2) % ports.length;
			anchorX = ports[oppositeIndex].x;
			anchorY = ports[oppositeIndex].y;
			return;
		}

		selected = model.findTopObjectAt(x, y);
		if (selected != null) {
			clearHover();
			model.selectOnly(selected);
			model.bringToFront(selected);
		} else {
			model.clearSelection();
			draggingSelection = true;
		}

		canvasPanel.repaint();
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (resizing) {
			resizing = false;
			resizeTarget = null;
			resizePortIndex = -1;
			canvasPanel.repaint();
			return;
		}

		if (draggingSelection) {
			if (selectionRect != null) {
				model.selectObjectsInside(selectionRect);
			}
			selectionRect = null;
			draggingSelection = false;
			canvasPanel.repaint();
		}
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		if (resizing) {
			resizeTarget.resizeByAnchor(anchorX, anchorY, e.getX(), e.getY(), resizePortIndex);
			resizeTarget.updatePorts();
			lastX = e.getX();
			lastY = e.getY();
			canvasPanel.repaint();
		} else if (draggingSelection) {
			int x = Math.min(pressX, e.getX());
			int y = Math.min(pressY, e.getY());
			int w = Math.abs(e.getX() - pressX);
			int h = Math.abs(e.getY() - pressY);
			selectionRect = new Rectangle(x, y, w, h);
			canvasPanel.repaint();
		} else if (selected != null) {
			int dx = e.getX() - lastX;
			int dy = e.getY() - lastY;
			selected.move(dx, dy);
			selected.updatePorts();
			lastX = e.getX();
			lastY = e.getY();
			canvasPanel.repaint();
		}
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		clearHover();
		hovered = model.findTopNonLinkObjectAt(e.getX(), e.getY());
		if (hovered != null) {
			hovered.setHovered(true);
		}
		canvasPanel.repaint();
	}

	private void clearHover() {
		if (hovered != null) {
			hovered.setHovered(false);
			hovered = null;
		}
	}
}
