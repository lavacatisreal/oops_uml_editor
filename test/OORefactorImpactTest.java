import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;

import handler.CreateAssociationHandler;
import model.CompositeObject;
import model.LinkEndpoint;
import model.OvalObject;
import model.Port;
import model.RectangleObject;
import model.UMLModel;
import model.UMLObject;
import model.link.AssociationLink;
import model.link.LinkObject;
import view.CanvasPanel;

public class OORefactorImpactTest {
	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "true");

		testSemanticMethods();
		testFindTopNonLinkObjectIgnoresLinks();
		testFindTopPortAtUsesLinkEndpoint();
		testLinkObjectUsesLinkEndpoint();
		testCreateLinkHandlerUsesLinkEndpoint();
		testGroupSelectedUsesSemanticLinkAndGroupChecks();
		testCanvasPaintCallsDrawPortsPolymorphically();

		System.out.println("OORefactorImpactTest passed");
	}

	private static void testSemanticMethods() {
		RectangleObject rect = new RectangleObject(10, 10, 100, 60);
		OvalObject oval = new OvalObject(150, 10, 100, 60);
		AssociationLink link = new AssociationLink(rect, 5, oval, 1);
		CompositeObject group = new CompositeObject(Arrays.asList(rect, oval));

		check(!rect.isLink(), "basic object should not be a link");
		check(rect.isLabelEditable(), "basic object should be label editable");
		check(link.isLink(), "link object should report isLink");
		check(!link.isLabelEditable(), "link object should not be label editable");
		check(group.isGroup(), "composite object should report isGroup");
		check(!group.isLink(), "composite object should not be a link");
	}

	private static void testFindTopNonLinkObjectIgnoresLinks() {
		RectangleObject left = new RectangleObject(0, 0, 100, 60);
		RectangleObject right = new RectangleObject(200, 0, 100, 60);
		AssociationLink link = new AssociationLink(left, 5, right, 1);

		UMLModel model = new UMLModel();
		model.add(link);

		check(model.findTopObjectAt(150, 30) == link, "plain hit test should find the link");
		check(model.findTopNonLinkObjectAt(150, 30) == null, "non-link hit test should ignore links");
	}

	private static void testFindTopPortAtUsesLinkEndpoint() {
		FakeEndpoint endpoint = new FakeEndpoint(40, 40);
		UMLModel model = new UMLModel();
		model.add(endpoint);

		UMLModel.PortHit hit = model.findTopPortAt(40, 40);
		check(hit != null, "findTopPortAt should find LinkEndpoint ports");
		check(hit.getEndpoint() == endpoint, "PortHit should store the LinkEndpoint abstraction");
		check(hit.getPortIndex() == 0, "PortHit should preserve the hit port index");
	}

	private static void testLinkObjectUsesLinkEndpoint() {
		FakeEndpoint source = new FakeEndpoint(20, 20);
		FakeEndpoint target = new FakeEndpoint(120, 20);
		AssociationLink link = new AssociationLink(source, 0, target, 0);

		BufferedImage image = new BufferedImage(160, 80, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			link.draw(graphics);
		} finally {
			graphics.dispose();
		}

		check(link.getSourceEndpoint() == source, "link should expose source endpoint abstraction");
		check(link.getTargetEndpoint() == target, "link should expose target endpoint abstraction");
		check(link.contains(70, 20), "link should hit-test between non-BasicObject endpoints");
		check(link.getBounds().equals(new Rectangle(20, 20, 100, 0)), "link bounds should use endpoint ports");
	}

	private static void testCreateLinkHandlerUsesLinkEndpoint() {
		FakeEndpoint source = new FakeEndpoint(20, 20);
		FakeEndpoint target = new FakeEndpoint(120, 20);

		UMLModel model = new UMLModel();
		model.add(source);
		model.add(target);

		CanvasPanel panel = new CanvasPanel(model);
		CreateAssociationHandler handler = new CreateAssociationHandler(model, panel);
		handler.mousePressed(mouseEvent(panel, MouseEvent.MOUSE_PRESSED, 20, 20));
		handler.mouseReleased(mouseEvent(panel, MouseEvent.MOUSE_RELEASED, 120, 20));

		LinkObject created = findLink(model);
		check(created != null, "CreateLinkHandler should create a link between LinkEndpoint objects");
		check(created.getSourceEndpoint() == source, "created link should keep source LinkEndpoint");
		check(created.getTargetEndpoint() == target, "created link should keep target LinkEndpoint");
	}

	private static void testGroupSelectedUsesSemanticLinkAndGroupChecks() {
		RectangleObject left = new RectangleObject(0, 0, 100, 60);
		RectangleObject right = new RectangleObject(200, 0, 100, 60);
		AssociationLink link = new AssociationLink(left, 5, right, 1);

		left.setSelected(true);
		right.setSelected(true);
		link.setSelected(true);

		UMLModel model = new UMLModel();
		model.add(left);
		model.add(right);
		model.add(link);
		model.groupSelected();

		check(countGroups(model) == 1, "groupSelected should create one composite group");
		check(countLinks(model) == 1, "groupSelected should keep the link outside the group");
		check(model.getAll().size() == 2, "groupSelected should leave one group and one link");

		UMLObject group = findGroup(model);
		check(group != null, "group should be findable through isGroup");
		model.selectOnly(group);
		model.ungroupSelected();

		check(countGroups(model) == 0, "ungroupSelected should remove the composite group");
		check(countLinks(model) == 1, "ungroupSelected should keep the existing link");
		check(model.getAll().size() == 3, "ungroupSelected should restore two objects and one link");
	}

	private static void testCanvasPaintCallsDrawPortsPolymorphically() {
		RectangleObject left = new RectangleObject(0, 0, 100, 60);
		RectangleObject right = new RectangleObject(200, 0, 100, 60);
		AssociationLink link = new AssociationLink(left, 5, right, 1);

		left.setSelected(true);
		link.setSelected(true);

		UMLModel model = new UMLModel();
		model.add(left);
		model.add(right);
		model.add(link);

		CanvasPanel panel = new CanvasPanel(model);
		panel.setSize(400, 300);

		BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			panel.paint(graphics);
		} finally {
			graphics.dispose();
		}
	}

	private static int countGroups(UMLModel model) {
		int count = 0;
		for (UMLObject obj : model.getAll()) {
			if (obj.isGroup()) {
				count++;
			}
		}
		return count;
	}

	private static int countLinks(UMLModel model) {
		int count = 0;
		for (UMLObject obj : model.getAll()) {
			if (obj.isLink()) {
				count++;
			}
		}
		return count;
	}

	private static UMLObject findGroup(UMLModel model) {
		for (UMLObject obj : model.getAll()) {
			if (obj.isGroup()) {
				return obj;
			}
		}
		return null;
	}

	private static LinkObject findLink(UMLModel model) {
		for (UMLObject obj : model.getAll()) {
			if (obj instanceof LinkObject) {
				return (LinkObject) obj;
			}
		}
		return null;
	}

	private static MouseEvent mouseEvent(CanvasPanel panel, int id, int x, int y) {
		return new MouseEvent(panel, id, System.currentTimeMillis(), 0, x, y, 1, false);
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}

	private static class FakeEndpoint extends UMLObject implements LinkEndpoint {
		private Port port;

		FakeEndpoint(int x, int y) {
			super(x, y, 20, 20);
			port = new Port(0, x, y);
		}

		@Override
		public void draw(Graphics g) {}

		@Override
		public boolean contains(int x, int y) {
			return getBounds().contains(x, y);
		}

		@Override
		public Rectangle getBounds() {
			return new Rectangle(getX() - 10, getY() - 10, getWidth(), getHeight());
		}

		@Override
		public int getPortAt(int x, int y) {
			return port.contains(x, y) ? port.getIndex() : -1;
		}

		@Override
		public Port getPort(int index) {
			return port;
		}
	}
}
