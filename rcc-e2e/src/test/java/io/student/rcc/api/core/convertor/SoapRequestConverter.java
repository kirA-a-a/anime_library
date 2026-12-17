package io.student.rcc.api.core.convertor;

import static io.student.rcc.api.core.convertor.SoapConverterFactory.XML;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPEnvelope;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPMessage;
import java.io.IOException;
import java.io.OutputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import okhttp3.RequestBody;
import okio.Buffer;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.w3c.dom.Document;
import retrofit2.Converter;

final class SoapRequestConverter<T> implements Converter<T, RequestBody> {
  final JAXBContext context;
  final String namespace;

  SoapRequestConverter(JAXBContext context, String namespace) {
    this.context = context;
    this.namespace = namespace;
  }

  @Override
  public RequestBody convert(final T value) throws IOException {

    try(ByteArrayOutputStream os = new ByteArrayOutputStream()) {
      SOAPMessage soapMessage = MessageFactory.newInstance().createMessage();
      Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();

      Marshaller marshaller = context.createMarshaller();
      marshaller.marshal(value, document);

      soapMessage.getSOAPBody().addDocument(document);

      SOAPEnvelope envelope = soapMessage.getSOAPPart().getEnvelope();

      envelope.addNamespaceDeclaration("tns", namespace);

      soapMessage.writeTo(os);

      return RequestBody.create(XML, os.toByteArray());
    } catch (SOAPException | ParserConfigurationException | JAXBException e) {
      throw new RuntimeException(e);
    }

  }
}
