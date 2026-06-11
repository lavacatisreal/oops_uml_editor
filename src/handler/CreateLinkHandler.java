package handler;

import java.awt.event.MouseEvent;

import model.LinkEndpoint;
import model.UMLModel;
import model.UMLModel.PortHit;
import model.link.LinkObject;
import view.CanvasPanel;

public abstract class CreateLinkHandler implements Handler {

	protected UMLModel model;
	protected CanvasPanel canvasPanel;

	private LinkEndpoint sourceObject;
	private int sourcePortIndex = -1;

	public CreateLinkHandler(UMLModel model, CanvasPanel canvasPanel) {
		this.model = model;
		this.canvasPanel = canvasPanel;
	}

	protected abstract LinkObject createLink(
			LinkEndpoint source, int sourcePort,
			LinkEndpoint target, int targetPort
	);

	@Override
	public void mousePressed(MouseEvent e) {
		sourceObject = null;
		sourcePortIndex = -1;

		PortHit hit = model.findTopPortAt(e.getX(), e.getY());
		if (hit != null) {
			sourceObject = hit.getEndpoint();
			sourcePortIndex = hit.getPortIndex();
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (sourceObject == null) return;

		PortHit hit = model.findTopPortAt(e.getX(), e.getY());
		if (hit != null && hit.getEndpoint() != sourceObject) {
			LinkObject link = createLink(sourceObject, sourcePortIndex, hit.getEndpoint(), hit.getPortIndex());
			model.add(link);
			canvasPanel.repaint();
		}

		sourceObject = null;
		sourcePortIndex = -1;
	}

	@Override
	public void mouseDragged(MouseEvent e) {}

	@Override
	public void mouseMoved(MouseEvent e) {}
}
