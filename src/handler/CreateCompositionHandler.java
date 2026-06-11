package handler;

import model.LinkEndpoint;
import model.UMLModel;
import model.link.CompositionLink;
import model.link.LinkObject;
import view.CanvasPanel;


public class CreateCompositionHandler extends CreateLinkHandler {


    public CreateCompositionHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected LinkObject createLink(LinkEndpoint source, int sourcePort,
                                     LinkEndpoint target, int targetPort) {
        return new CompositionLink(source, sourcePort, target, targetPort);
    }
}
