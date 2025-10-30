package nz.ac.massey.cs.rss.runner;

import nz.ac.massey.cs.sdc.parsers.Rss;
import nz.ac.massey.cs.sdc.parsers.RssChannel;
import nz.ac.massey.cs.sdc.parsers.RssItem;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.Unmarshaller;
import javax.xml.namespace.QName;
import java.io.File;
import java.util.List;

public class RSSParserRunner {
    public static void main(String[] args) {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(Rss.class);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

            File rssXmlFile = new File("media-technology.xml");
            if (!rssXmlFile.exists()) {
                System.err.println("Error: media-technology.xml file not found in project root directory, please check the file path!");
                return;
            }

            // Unmarshal XML data: handle based on actual type, could be Rss or JAXBElement<Rss>
            Object unmarshalledObj = unmarshaller.unmarshal(rssXmlFile);
            Rss rssFeed;

            // Key fix: determine the actual type of unmarshalled result
            if (unmarshalledObj instanceof JAXBElement) {
                rssFeed = ((JAXBElement<Rss>) unmarshalledObj).getValue();
            } else if (unmarshalledObj instanceof Rss) {
                rssFeed = (Rss) unmarshalledObj;
            } else {
                System.err.println("Error: Unmarshalled result is not the expected Rss type");
                return;
            }

            RssChannel channel = rssFeed.getChannel();
            if (channel == null) {
                System.err.println("Error: <channel> element not found in XML file, does not comply with RSS 2.0 schema specification!");
                return;
            }

            List<RssItem> rssItems = channel.getItem();
            if (rssItems.isEmpty()) {
                System.out.println("Note: No <item> elements contained in XML file");
                return;
            }

            // Iterate through each item, extract and print title, description, link
            for (RssItem item : rssItems) {
                // Process title
                String title = getElementValue(item.getTitleOrDescriptionOrLink(), "title", "No title");
                System.out.println("title: '" + title + "'");

                // Process description
                String description = getElementValue(item.getTitleOrDescriptionOrLink(), "description", "");
                System.out.println("description:");
                System.out.println(description);

                // Process link
                String link = getElementValue(item.getTitleOrDescriptionOrLink(), "link", "No link");
                System.out.println("link:");
                System.out.println(link + "\n"); // Add blank line separator after each item output
            }

        } catch (ClassCastException e) {
            System.err.println("Error: XML file structure does not match RSS 2.0 schema, cannot be converted to Rss type!");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("An exception occurred during parsing:");
            e.printStackTrace();
        }
    }

    /**
     * Get the value of the element with the specified name from the JAXB element list
     */
    private static String getElementValue(List<Object> elements, String elementName, String defaultValue) {
        for (Object obj : elements) {
            if (obj instanceof JAXBElement) {
                JAXBElement<?> element = (JAXBElement<?>) obj;
                QName qname = element.getName();
                if (elementName.equals(qname.getLocalPart())) {
                    Object value = element.getValue();
                    if (value != null && !value.toString().trim().isEmpty()) {
                        return value.toString().trim();
                    }
                }
            }
        }
        return defaultValue;
    }
}