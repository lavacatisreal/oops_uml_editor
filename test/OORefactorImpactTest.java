import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;

import model.CompositeObject;
import model.OvalObject;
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

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
