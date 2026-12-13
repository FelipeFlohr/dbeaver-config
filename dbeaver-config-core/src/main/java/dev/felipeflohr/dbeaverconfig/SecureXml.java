package dev.felipeflohr.dbeaverconfig;

import org.jspecify.annotations.NullMarked;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;

@NullMarked
final class SecureXml {

    private static final XMLInputFactory FACTORY = hardenedFactory();

    private SecureXml() {
    }

    static XMLStreamReader reader(InputStream inputStream) throws XMLStreamException {
        return FACTORY.createXMLStreamReader(inputStream);
    }

    private static XMLInputFactory hardenedFactory() {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        return factory;
    }
}
