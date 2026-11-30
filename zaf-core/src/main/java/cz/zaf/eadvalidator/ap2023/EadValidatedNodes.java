package cz.zaf.eadvalidator.ap2023;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Tracks which DOM nodes have been validated by rules.
 *
 * Provides JAXB-to-DOM mapping using the position of the element in document
 * order. The loader stores for each JAXB object the index of the element it
 * was unmarshalled from, the same index identifies the element in the DOM.
 * The mapping does not depend on formatting of the XML (line breaks,
 * indentation).
 */
public class EadValidatedNodes {

	private final Set<Node> validatedNodes = new HashSet<>();

	/**
	 * All DOM elements in document order.
	 * Built lazily on first use.
	 */
	private List<Element> domElements;

	private final EadLoader eadLoader;

	public EadValidatedNodes(EadLoader eadLoader) {
		this.eadLoader = eadLoader;
	}

	// ---- JAXB-based marking (resolves JAXB object to DOM element via position) ----

	/**
	 * Mark a JAXB object's corresponding DOM element and its entire subtree
	 * (all descendant elements, their attributes, and text nodes) as validated.
	 *
	 * @param jaxbObject JAXB object to mark
	 * @return the corresponding DOM element
	 * @throws IllegalStateException if DOM element cannot be found for the JAXB object
	 */
	public Element markValidatedTreeJaxb(Object jaxbObject) {
		Element domElement = requireDomElement(jaxbObject);
		markValidatedTreeDom(domElement);
		return domElement;
	}

	/**
	 * Mark a JAXB object's corresponding DOM element and its attributes as validated,
	 * but NOT its child elements. Useful when a rule validates the element itself
	 * but child content is validated by other rules.
	 *
	 * @param jaxbObject JAXB object to mark
	 * @return the corresponding DOM element
	 * @throws IllegalStateException if DOM element cannot be found for the JAXB object
	 */
	public Element markValidatedElementJaxb(Object jaxbObject) {
		Element domElement = requireDomElement(jaxbObject);
		markValidatedElementDom(domElement);
		return domElement;
	}

	/**
	 * Mark a specific attribute on a JAXB object's corresponding DOM element as validated.
	 * In JAXB, attributes are plain Java values (e.g. persname.getLocaltype()),
	 * so there is no JAXB object for the attribute itself — we need the parent
	 * JAXB object and the attribute name.
	 *
	 * @param jaxbObject JAXB object owning the attribute
	 * @param attributeName local name of the attribute (e.g. "localtype", "level")
	 * @return the DOM Attr node
	 * @throws IllegalStateException if DOM element or attribute cannot be found
	 */
	public Attr markValidatedAttributeJaxb(Object jaxbObject, String attributeName) {
		Element domElement = requireDomElement(jaxbObject);
		validatedNodes.add(domElement);
		return requireAttributeDom(domElement, attributeName);
	}

	/**
	 * Mark only a specific attribute on a JAXB object's DOM element as validated,
	 * without marking the element itself.
	 *
	 * @param jaxbObject JAXB object owning the attribute
	 * @param attributeName local name of the attribute
	 * @return the DOM Attr node
	 * @throws IllegalStateException if DOM element or attribute cannot be found
	 */
	public Attr markValidatedAttributeOnlyJaxb(Object jaxbObject, String attributeName) {
		Element domElement = requireDomElement(jaxbObject);
		return requireAttributeDom(domElement, attributeName);
	}

	/**
	 * Mark the text/CDATA content of a JAXB object's corresponding DOM element
	 * as validated. Does not mark the element itself or its attributes.
	 *
	 * Use when a rule validates the text value (e.g. recordid.getContent())
	 * but not the element's attributes.
	 *
	 * @param jaxbObject JAXB object whose text content to mark
	 * @throws IllegalStateException if DOM element cannot be found
	 */
	public void markValidatedContentJaxb(Object jaxbObject) {
		Element domElement = requireDomElement(jaxbObject);
		markValidatedContentDom(domElement);
	}

	// ---- DOM-based marking ----

	/**
	 * Mark a DOM element and its entire subtree (all descendant elements,
	 * their attributes, and text nodes) as validated.
	 */
	public void markValidatedTreeDom(Node node) {
		validatedNodes.add(node);

		// Mark attributes
		if (node instanceof Element element) {
			NamedNodeMap attrs = element.getAttributes();
			if (attrs != null) {
				for (int i = 0; i < attrs.getLength(); i++) {
					validatedNodes.add(attrs.item(i));
				}
			}
		}

		// Mark children recursively
		NodeList children = node.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			markValidatedTreeDom(children.item(i));
		}
	}

	/**
	 * Mark a DOM element as validated (only the element node itself).
	 * Attributes and child nodes are NOT marked — they must be marked
	 * explicitly by the rule that validates them.
	 */
	public void markValidatedElementDom(Element element) {
		validatedNodes.add(element);
	}

	/**
	 * Mark the text/CDATA child nodes of a DOM element as validated.
	 * Does not mark the element itself or its attributes.
	 */
	public void markValidatedContentDom(Element element) {
		NodeList children = element.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node child = children.item(i);
			if (child.getNodeType() == Node.TEXT_NODE
					|| child.getNodeType() == Node.CDATA_SECTION_NODE) {
				validatedNodes.add(child);
			}
		}
	}

	/**
	 * Mark a specific attribute and its owning element as validated.
	 *
	 * @param element DOM element owning the attribute
	 * @param attributeName local name of the attribute
	 * @return the DOM Attr node
	 * @throws IllegalStateException if the attribute does not exist on the element
	 */
	public Attr markValidatedAttributeDom(Element element, String attributeName) {
		validatedNodes.add(element);
		return requireAttributeDom(element, attributeName);
	}

	/**
	 * Mark only a specific attribute on a DOM element as validated,
	 * without marking the element itself.
	 */
	public Attr markValidatedAttributeOnlyDom(Element element, String attributeName) {
		return requireAttributeDom(element, attributeName);
	}

	/**
	 * Mark a single DOM node as validated (without descendants or attributes).
	 */
	public void markValidatedNode(Node node) {
		validatedNodes.add(node);
	}

	// ---- Resolution helpers (throw on missing) ----

	/**
	 * Find the DOM element for a JAXB object, throwing if not found.
	 */
	public Element requireDomElement(Object jaxbObject) {
		Element domElement = findDomElement(jaxbObject);
		if (domElement == null) {
			throw new IllegalStateException(
					"Cannot find DOM element for JAXB object: " + jaxbObject.getClass().getSimpleName()
							+ ". Position mapping failed.");
		}
		return domElement;
	}

	/**
	 * Find a DOM attribute by name, mark it as validated, and throw if not found.
	 */
	private Attr requireAttributeDom(Element element, String attributeName) {
		Attr attr = element.getAttributeNode(attributeName);
		if (attr == null) {
			throw new IllegalStateException(
					"Attribute '" + attributeName + "' not found on element <"
							+ element.getNodeName() + ">.");
		}
		validatedNodes.add(attr);
		return attr;
	}

	// ---- Query methods ----

	/**
	 * Check if a node has been validated.
	 */
	public boolean isValidated(Node node) {
		return validatedNodes.contains(node);
	}

	/**
	 * Find the DOM element corresponding to a JAXB object.
	 *
	 * Uses the index of the element in document order. JAXB (StAX) and DOM
	 * (SAX) read the same document, so the n-th start element is the same
	 * element in both of them.
	 *
	 * @return the DOM element or null if the object was not unmarshalled
	 *         from the document
	 */
	public Element findDomElement(Object jaxbObject) {
		int index = eadLoader.getEadElementIndex(jaxbObject);
		if (index < 0) {
			return null;
		}

		List<Element> elements = getDomElements();
		if (index >= elements.size()) {
			return null;
		}
		return elements.get(index);
	}

	/**
	 * Find all unvalidated EAD elements in the document.
	 * Only checks elements in the given namespace.
	 * Skips non-EAD elements (e.g. CAM elements inside objectxmlwrap).
	 */
	public List<Node> findUnvalidatedElements(String eadNamespaceUri) {
		List<Node> unvalidated = new ArrayList<>();
		Document doc = eadLoader.getDocument();
		if (doc == null) {
			return unvalidated;
		}
		collectUnvalidatedElements(doc.getDocumentElement(), eadNamespaceUri, unvalidated);
		return unvalidated;
	}

	private void collectUnvalidatedElements(Element element, String eadNamespaceUri,
			List<Node> unvalidated) {
		// Only check EAD namespace elements
		if (!eadNamespaceUri.equals(element.getNamespaceURI())) {
			return;
		}

		if (!isValidated(element)) {
			unvalidated.add(element);
		} else {
			// check all attributes of the element (if itself is validated)
			var attrNodes = element.getAttributes();
			if (attrNodes != null) {
				for (int i = 0; i < attrNodes.getLength(); i++) {
					var attrNode = attrNodes.item(i);
					if (attrNode instanceof org.w3c.dom.Attr attr) {
						if (!isValidated(attr)) {
							unvalidated.add(attrNode);
						}
					}

				}
			}
		}		

		// Check child elements recursively
		NodeList children = element.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node child = children.item(i);
			if (child instanceof Element childElement) {
				collectUnvalidatedElements(childElement, eadNamespaceUri, unvalidated);
			}
		}
	}

	// ---- Internal: elements in document order ----

	private List<Element> getDomElements() {
		if (domElements == null) {
			List<Element> elements = new ArrayList<>();
			Document doc = eadLoader.getDocument();
			if (doc != null && doc.getDocumentElement() != null) {
				collectElements(doc.getDocumentElement(), elements);
			}
			domElements = elements;
		}
		return domElements;
	}

	private void collectElements(Element element, List<Element> elements) {
		elements.add(element);

		NodeList children = element.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node child = children.item(i);
			if (child instanceof Element childElement) {
				collectElements(childElement, elements);
			}
		}
	}
}
