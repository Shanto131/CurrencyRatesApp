package com.example.currencyratesapp;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

public final class Parser {
    private Parser() {
    }

    public static List<CurrencyRate> parse(InputStream inputStream)
            throws ParserConfigurationException, SAXException, IOException {
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream must not be null");
        }

        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

        XMLReader reader = factory.newSAXParser().getXMLReader();
        reader.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
        RateHandler handler = new RateHandler();
        reader.setContentHandler(handler);
        reader.parse(new InputSource(inputStream));

        if (handler.rates.isEmpty()) {
            throw new SAXException("The response did not contain any valid currency rates");
        }
        return handler.rates;
    }

    private static final class RateHandler extends DefaultHandler {
        private final List<CurrencyRate> rates = new ArrayList<>();
        private final Set<String> seenCodes = new HashSet<>();
        private Item currentItem;
        private String currentField;
        private StringBuilder fieldValue;

        @Override
        public void startElement(String uri, String localName, String qualifiedName, Attributes attributes) {
            String elementName = elementName(localName, qualifiedName);
            if ("item".equals(elementName)) {
                currentItem = new Item();
            } else if (currentItem != null
                    && ("targetCurrency".equals(elementName)
                    || "targetName".equals(elementName)
                    || "exchangeRate".equals(elementName))) {
                currentField = elementName;
                fieldValue = new StringBuilder();
            }
        }

        @Override
        public void characters(char[] characters, int start, int length) {
            if (fieldValue != null) {
                fieldValue.append(characters, start, length);
            }
        }

        @Override
        public void endElement(String uri, String localName, String qualifiedName) {
            String elementName = elementName(localName, qualifiedName);
            if (currentItem != null && elementName.equals(currentField)) {
                String value = fieldValue.toString().trim();
                if ("targetCurrency".equals(currentField)) {
                    currentItem.code = value.toUpperCase(Locale.ROOT);
                } else if ("targetName".equals(currentField)) {
                    currentItem.name = value;
                } else if ("exchangeRate".equals(currentField)) {
                    currentItem.rate = value;
                }
                currentField = null;
                fieldValue = null;
            } else if ("item".equals(elementName) && currentItem != null) {
                addCurrentItem();
            }
        }

        private void addCurrentItem() {
            String code = currentItem.code;
            if (code != null && code.matches("[A-Z]{3}") && currentItem.rate != null) {
                try {
                    double rate = Double.parseDouble(currentItem.rate);
                    if (Double.isFinite(rate) && rate > 0.0 && seenCodes.add(code)) {
                        rates.add(new CurrencyRate(code, currentItem.name == null ? "" : currentItem.name, rate));
                    }
                } catch (NumberFormatException ignored) {
                    // Invalid individual items are skipped; valid entries remain available.
                }
            }
            currentItem = null;
            currentField = null;
            fieldValue = null;
        }

        private static String elementName(String localName, String qualifiedName) {
            String name = localName == null || localName.isEmpty() ? qualifiedName : localName;
            int namespaceSeparator = name.indexOf(':');
            return namespaceSeparator >= 0 ? name.substring(namespaceSeparator + 1) : name;
        }
    }

    private static final class Item {
        private String code;
        private String name;
        private String rate;
    }
}
