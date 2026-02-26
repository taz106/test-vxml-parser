package com.infosys.hometask;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.infosys.hometask.model.FieldDocument;
import com.infosys.hometask.repository.FieldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class VxmlFieldParser implements ApplicationRunner {

    private final FieldRepository fieldRepository;

    private record Field(String field, List<String> items) {
    }

    @Override
    public void run(ApplicationArguments args) {
        Path xmlPath = Paths.get("vol", "SampleVXML.xml");
        if (!Files.exists(xmlPath)) {
            System.out.println("[VXML] XML file not found at: " + xmlPath.toAbsolutePath());
            return;
        }

        XmlMapper xmlMapper = new XmlMapper();
        JsonNode root;
        try {
            root = xmlMapper.readTree(Files.newInputStream(xmlPath));
        } catch (IOException e) {
            System.out.println("[VXML] Failed to parse XML: " + e.getMessage());
            return;
        }

        List<JsonNode> fieldNodes = new ArrayList<>();
        collectFieldNodes(root, fieldNodes);

        List<Field> fields = new ArrayList<>();
        for (JsonNode fieldNode : fieldNodes) {
            String fieldName = extractFieldName(fieldNode);

            List<JsonNode> itemNodes = new ArrayList<>();
            collectItemNodes(fieldNode, itemNodes);

            List<String> items = new ArrayList<>();
            for (JsonNode itemNode : itemNodes) {
                String value = extractItemValue(itemNode);
                if (value != null && !value.isBlank()) {
                    items.add(value.trim());
                }
            }

            fields.add(new Field(fieldName, items));
        }

        System.out.println("========== VXML FIELD PARSE RESULT ==========");
        if (fields.isEmpty()) {
            System.out.println("[VXML] No <field> elements found.");
        } else {
            for (Field field : fields) {
                System.out.println("Field: " + field.field() + " -> " + field.items());
            }
        }
        System.out.println("=============================================");

        if (!fields.isEmpty()) {
            List<FieldDocument> documents = fields.stream()
                    .map(f -> new FieldDocument(null, f.field(), f.items()))
                    .toList();
            fieldRepository.saveAll(documents);
            System.out.println("[VXML] Successfully inserted " + documents.size() + " fields into MongoDB.");
        }
    }

    private static void collectFieldNodes(JsonNode node, List<JsonNode> result) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String name = entry.getKey();
                JsonNode child = entry.getValue();
                if ("field".equals(name)) {
                    if (child.isArray()) {
                        child.forEach(result::add);
                    } else {
                        result.add(child);
                    }
                }
                collectFieldNodes(child, result);
            });
        } else if (node.isArray()) {
            node.forEach(child -> collectFieldNodes(child, result));
        }
    }

    private static void collectItemNodes(JsonNode node, List<JsonNode> result) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String name = entry.getKey();
                JsonNode child = entry.getValue();
                if ("item".equals(name)) {
                    if (child.isArray()) {
                        child.forEach(item -> {
                            if (!item.has("dtmf") && !item.has("@dtmf")) {
                                result.add(item);
                            }
                        });
                    } else {
                        if (!child.has("dtmf") && !child.has("@dtmf")) {
                            result.add(child);
                        }
                    }
                }
                collectItemNodes(child, result);
            });
        } else if (node.isArray()) {
            node.forEach(child -> collectItemNodes(child, result));
        }
    }

    private static String extractFieldName(JsonNode fieldNode) {
        if (fieldNode == null) {
            return "<unknown>";
        }
        if (fieldNode.has("@name")) {
            return fieldNode.get("@name").asText();
        }
        if (fieldNode.has("name")) {
            return fieldNode.get("name").asText();
        }
        return "<unknown>";
    }

    private static String extractItemValue(JsonNode itemNode) {
        if (itemNode == null) {
            return null;
        }

        // Prefer the textual content inside any <tag> child of <item>
        if (itemNode.has("tag")) {
            JsonNode tagNode = itemNode.get("tag");
            String fromTag = extractTextFromNode(tagNode);
            if (fromTag != null && !fromTag.isBlank()) {
                String trimmed = fromTag.trim();
                if (trimmed.endsWith(";")) {
                    trimmed = trimmed.substring(0, trimmed.length() - 1);
                }
                return trimmed;
            }
        }

        // Fallback: any direct textual content in the <item> itself
        String direct = extractTextFromNode(itemNode);
        if (direct != null && !direct.isBlank()) {
            return direct.trim();
        }

        return null;
    }

    private static String extractTextFromNode(JsonNode node) {
        if (node == null) {
            return null;
        }
        if (node.isTextual()) {
            return node.asText();
        }
        if (node.has("")) {
            JsonNode text = node.get("");
            if (text.isTextual()) {
                return text.asText();
            }
        }
        if (node.has("value")) {
            JsonNode text = node.get("value");
            if (text.isTextual()) {
                return text.asText();
            }
        }
        return null;
    }
}
