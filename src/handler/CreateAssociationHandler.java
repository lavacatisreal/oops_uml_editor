
package handler;

import model.LinkEndpoint;
import model.UMLModel;
import model.link.AssociationLink;
import model.link.LinkObject;
import view.CanvasPanel;

public class CreateAssociationHandler extends CreateLinkHandler {

    public CreateAssociationHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected LinkObject createLink(LinkEndpoint source, int sourcePort,
                                     LinkEndpoint target, int targetPort) {
        return new AssociationLink(source, sourcePort, target, targetPort);
    }
}
