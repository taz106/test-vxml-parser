package com.infosys.hometask;

import com.infosys.hometask.model.FieldDocument;
import com.infosys.hometask.repository.FieldRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VxmlFieldParserTest {

    @Mock
    private FieldRepository fieldRepository;

    @Mock
    private ApplicationArguments applicationArguments;

    private VxmlFieldParser vxmlFieldParser;

    private final Path volPath = Paths.get("vol");
    private final Path xmlPath = volPath.resolve("SampleVXML.xml");

    @BeforeEach
    void setUp() throws IOException {
        vxmlFieldParser = new VxmlFieldParser(fieldRepository);
        if (!Files.exists(volPath)) {
            Files.createDirectories(volPath);
        }
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(xmlPath);
        // We don't delete volPath if it existed before, but in this context it's safer
        // to leave it or clean up carefully
    }

    @Test
    void testRun_WithValidXml() throws IOException {
        // Arrange
        String xmlContent = """
                <vxml>
                    <form id="main">
                        <field name="favorite_color">
                            <item>Red</item>
                            <item>Green</item>
                            <item>Blue</item>
                        </field>
                        <field name="age">
                            <item>
                                <tag>value=18;</tag>
                            </item>
                            <item dtmf="1">19</item>
                        </field>
                    </form>
                </vxml>
                """;
        Files.writeString(xmlPath, xmlContent);

        // Act
        vxmlFieldParser.run(applicationArguments);

        // Assert
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<FieldDocument>> captor = ArgumentCaptor.forClass(List.class);
        verify(fieldRepository).saveAll(captor.capture());

        List<FieldDocument> savedDocs = captor.getValue();
        assertEquals(2, savedDocs.size());

        FieldDocument colorDoc = savedDocs.stream()
                .filter(d -> "favorite_color".equals(d.getField()))
                .findFirst()
                .orElseThrow();
        assertEquals(List.of("Red", "Green", "Blue"), colorDoc.getItems());

        FieldDocument ageDoc = savedDocs.stream()
                .filter(d -> "age".equals(d.getField()))
                .findFirst()
                .orElseThrow();
        // Item with dtmf="1" should be filtered out by logic (if it has @dtmf
        // attribute)
        // In the XML mapper, attributes are often prefixed with @
        assertEquals(1, ageDoc.getItems().size());
        assertEquals("value=18", ageDoc.getItems().get(0));
    }

    @Test
    void testRun_FileNotFound() throws IOException {
        // Ensure file does not exist
        Files.deleteIfExists(xmlPath);

        // Act
        vxmlFieldParser.run(applicationArguments);

        // Assert
        verify(fieldRepository, never()).saveAll(any());
    }

    @Test
    void testRun_EmptyFields() throws IOException {
        // Arrange
        String xmlContent = "<vxml></vxml>";
        Files.writeString(xmlPath, xmlContent);

        // Act
        vxmlFieldParser.run(applicationArguments);

        // Assert
        verify(fieldRepository, never()).saveAll(any());
    }
}
