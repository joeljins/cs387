package agents.custom;

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class BTParser {
    public static BT.Task parse(String path, BT.Context ctx) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(path));
        Element root = doc.getDocumentElement(); // <BehaviorTree>
        NodeList kids = root.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++)
            if (kids.item(i) instanceof Element) return build((Element) kids.item(i), ctx);
        throw new IllegalArgumentException("Empty tree");
    }

    private static BT.Task build(Element e, BT.Context ctx) {
        BT.Task t;
        switch (e.getTagName()) {
            case "Sequence": t = new BT.Sequence(ctx); break;
            case "Selector": t = new BT.Selector(ctx); break;
            case "Inverter": t = new BT.Inverter(ctx); break;
            case "Succeeder": t = new BT.Succeeder(ctx); break;
            case "Task":
            case "Condition":
            case "Action":
                return BT.makeLeaf(e.getAttribute("name"), ctx);
            default: throw new IllegalArgumentException("Unknown node: " + e.getTagName());
        }
        NodeList kids = e.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++)
            if (kids.item(i) instanceof Element) t.addChild(build((Element) kids.item(i), ctx));
        return t;
    }
}
