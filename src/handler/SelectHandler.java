package handler;

import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import model.UMLModel;
import model.UMLModel.PortHit;
import model.UMLObject;
import view.CanvasPanel;

public class SelectHandler implements Handler {
	private UMLModel model;
	private UMLObject hovered;
	private CanvasPanel canvasPanel;
	private SelectOperation currentOperation;

	public SelectHandler(UMLModel model, CanvasPanel canvasPanel) {
		this.model = model;
		this.canvasPanel = canvasPanel;
	}

	public boolean isResizing() {
		return currentOperation != null && currentOperation.isResizing();
	}

	public UMLObject getResizeTarget() {
		return currentOperation == null ? null : currentOperation.getResizeTarget();
	}

	public Rectangle getSelectionRect() {
		return currentOperation == null ? null : currentOperation.getSelectionRect();
	}

	@Override
	public void mousePressed(MouseEvent e) {
		int x = e.getX(), y = e.getY();
		currentOperation = null;

		PortHit portHit = model.findTopPortAt(x, y);
		if (portHit != null) {
			currentOperation = new ResizeOperation(portHit.getObject(), portHit.getPortIndex(), canvasPanel);
			return;
		}

		UMLObject selected = model.findTopObjectAt(x, y);
		if (selected != null) {
			clearHover();
			model.selectOnly(selected);
			model.bringToFront(selected);
			currentOperation = new MoveOperation(selected, canvasPanel, x, y);
		} else {
			model.clearSelection();
			currentOperation = new MarqueeSelectionOperation(model, canvasPanel, x, y);
		}

		canvasPanel.repaint();
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (currentOperation != null) {
			currentOperation.mouseReleased(e);
			currentOperation = null;
		}
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		if (currentOperation != null) {
			currentOperation.mouseDragged(e);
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
