package handler;

import model.LinkEndpoint;
import model.UMLModel;
import model.link.GeneralizationLink;
import model.link.LinkObject;
import view.CanvasPanel;

public class CreateGeneralizationHandler extends CreateLinkHandler {

    public CreateGeneralizationHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected LinkObject createLink(LinkEndpoint source, int sourcePort,
                                     LinkEndpoint target, int targetPort) {
        return new GeneralizationLink(source, sourcePort, target, targetPort);
    }
}
