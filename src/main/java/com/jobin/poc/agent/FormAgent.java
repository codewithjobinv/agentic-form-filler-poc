package com.jobin.poc.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.jobin.poc.ai.AiClient;
import com.jobin.poc.automation.BrowserTool;
import com.jobin.poc.service.ProfileStore;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FormAgent {

    private final ProfileStore profileStore;
    private final AiClient aiClient;
    private final BrowserTool browserTool;

    public FormAgent(ProfileStore profileStore,
                     AiClient aiClient,
                     BrowserTool browserTool) {
        this.profileStore = profileStore;
        this.aiClient = aiClient;
        this.browserTool = browserTool;
    }

    public List<Map<String, String>> plan(String url, String profileName) {
        try {
            // 1. Load profile
            JsonNode profile = profileStore.load("profiles/" + profileName);

            // 2. Open browser
            browserTool.open(url);

            // 3. Extract fields
            var fields = browserTool.extractFields();
            System.out.println("DEBUG: Extracted " + fields.size() + " fields from Playwright.");
            System.out.println("DEBUG: Extracted Field Labels: " + fields.stream()
                    .map(f -> (String)f.getOrDefault("label", "N/A"))
                    .filter(l -> !l.equals("NO_LABEL"))
                    .toList());
            
            // 4. Ask AI to reason
            Map<String, String> aiMapping = aiClient.mapFields(profile, fields);
            System.out.println("DEBUG: AI returned " + aiMapping.size() + " mapped fields.");

            // 5. Enhance mapping with labels for UI
            List<Map<String, String>> plan = new ArrayList<>();
            Map<String, Map<String, Object>> fieldsBySelector = new HashMap<>();
            for (var f : fields) {
                fieldsBySelector.put((String) f.get("selector"), f);
            }

            for (var entry : aiMapping.entrySet()) {
                String selector = entry.getKey();
                String value = entry.getValue();

                String label = selector; // default
                if (fieldsBySelector.containsKey(selector)) {
                    var f = fieldsBySelector.get(selector);
                    String l = (String) f.get("label");
                    if (l != null && !l.isBlank()) {
                        label = l;
                    } else {
                        String n = (String) f.get("name");
                        if (n != null && !n.isBlank()) {
                            label = n;
                        }
                    }
                }

                plan.add(Map.of(
                        "selector", selector,
                        "label", label,
                        "value", value
                ));
            }
            return plan;

        } catch (Exception e) {
            throw new RuntimeException("Planning failed", e);
        }
    }

    public void execute(Map<String, String> fieldMapping) {
        System.out.println("Executing plan...");
        fieldMapping.forEach((selector, value) -> {
            System.out.println("Fill " + selector + " with " + value);
            // 5. Fill fields (Automation)
            browserTool.fillField(selector, value);
        });
        System.out.println("Execution finished.");
    }

    public void start() {
        try {
            var plan = plan("https://aarpn.com/index.php/dummy-application-form/", "profile.json");
            System.out.println("AI decided on the following actions:");
            
            Map<String, String> mapping = new HashMap<>();
            for (var item : plan) {
                System.out.println(item.get("label") + " (" + item.get("selector") + ") -> " + item.get("value"));
                mapping.put(item.get("selector"), item.get("value"));
            }
            
            execute(mapping);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
