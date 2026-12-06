package com.baerly.vaultnote.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.net.URI;

@Service
public class ToolService {

	private final RestClient restClient = RestClient.create();

	public String fetchLinkPreview(String urlString) throws Exception {
		if (urlString == null || urlString.isBlank()) {
			throw new IllegalArgumentException("URL cannot be null or blank");
		}

		URI uri = new URI(urlString);
		String scheme = uri.getScheme();
		if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
			throw new IllegalArgumentException("Only HTTP and HTTPS schemes are allowed");
		}

		String host = uri.getHost();
		if (host == null || "localhost".equalsIgnoreCase(host) || host.startsWith("127.")) {
			throw new IllegalArgumentException("Invalid or disallowed host");
		}

		for (java.net.InetAddress addr : java.net.InetAddress.getAllByName(host)) {
			if (addr.isLoopbackAddress() || addr.isAnyLocalAddress()
					|| addr.isSiteLocalAddress() || addr.isLinkLocalAddress()) {
				throw new IllegalArgumentException("Invalid or disallowed host");
			}
		}

		String response = restClient.get()
				.uri(uri)
				.retrieve()
				.body(String.class);

		if (response == null) {
			return "";
		}
		return response.substring(0, Math.min(response.length(), 300));
	}

	public String parseXmlNote(String xmlContent) throws Exception {
		if (xmlContent == null || xmlContent.isBlank()) {
			throw new IllegalArgumentException("XML content cannot be null or blank");
		}

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
		dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		dbf.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
		dbf.setXIncludeAware(false);
		dbf.setExpandEntityReferences(false);
		Document doc = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(xmlContent)));
		return doc.getDocumentElement().getTextContent();
	}

}