package handler;

import java.awt.event.MouseEvent;

import model.BasicObject;
import model.UMLModel;
import model.UMLModel.PortHit;
import model.link.LinkObject;
import view.CanvasPanel;

public abstract class CreateLinkHandler implements Handler {

	protected UMLModel model;
	protected CanvasPanel canvasPanel;

	private BasicObject sourceObject;
	private int sourcePortIndex = -1;

	public CreateLinkHandler(UMLModel model, CanvasPanel canvasPanel) {
		this.model = model;
		this.canvasPanel = canvasPanel;
	}

	protected abstract LinkObject createLink(
			BasicObject source, int sourcePort,
			BasicObject target, int targetPort
	);

	@Override
	public void mousePressed(MouseEvent e) {
		sourceObject = null;
		sourcePortIndex = -1;

		PortHit hit = model.findTopPortAt(e.getX(), e.getY());
		if (hit != null) {
			sourceObject = hit.getObject();
			sourcePortIndex = hit.getPortIndex();
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (sourceObject == null) return;

		PortHit hit = model.findTopPortAt(e.getX(), e.getY());
		if (hit != null && hit.getObject() != sourceObject) {
			LinkObject link = createLink(sourceObject, sourcePortIndex, hit.getObject(), hit.getPortIndex());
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
