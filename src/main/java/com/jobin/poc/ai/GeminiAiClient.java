package com.jobin.poc.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class GeminiAiClient implements AiClient {

    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;

    public GeminiAiClient(ChatModel chatModel, ObjectMapper objectMapper) {
        this.chatModel = chatModel;
        this.objectMapper = objectMapper;
    }

    @Override
    public Map<String, String> mapFields(JsonNode profile, List<Map<String, Object>> formFields) {
        try {
            String profileJson = objectMapper.writeValueAsString(profile);
            String fieldsJson = objectMapper.writeValueAsString(formFields);

            String promptText = """
                You are an intelligent form-filling agent.
                
                I have a User Profile:
                %s
                
                And a list of Form Fields from a web page:
                %s
                
                Your task is to map the User Profile data to the Form Fields.
                
                Rules:
                1. Return a JSON object where the key is the field's "selector" and the value is the data to fill.
                2. Only include fields you are confident about.
                3. If a field requires a format (e.g., date), convert the profile data to that format.
                4. For checkboxes:
                   - If the label matches a boolean in profile, set value to "true" (checked) or "false" (unchecked).
                   - If it's a list of interests, set value to "true" for those present in profile.
                5. For radio buttons:
                   - Return the selector of the radio button option that should be selected.
                   - Value should be "click".
                6. For dropdowns/select:
                   - Return the "value" attribute of the option that matches the profile.
                   - Example: If profile says "Male" and dropdown has options ["Mr", "Mrs"], map "Male" to "Mr".
                7. For Date of Birth:
                   - If the form uses separate fields for Day, Month, Year, map them individually.
                   - If it's a single field, format as YYYY-MM-DD unless otherwise specified by placeholder/label.
                   - Look for fields labeled "Date of Birth", "DoB", or "Month", "Year" near "Date of Birth".
                8. Be proactive! If the profile has "occupation" and the form asks for "Job Title", map it.
                9. Do NOT return markdown formatting, just the raw JSON.
                
                Output format example:
                {
                    "#first_name": "John",
                    "[name='email']": "john@example.com",
                    "#gender_male": "click",
                    "#newsletter": "true"
                }
                """.formatted(profileJson, fieldsJson);

            String response = chatModel.call(new Prompt(promptText))
                    .getResult()
                    .getOutput()
                    .getContent();
            
            // Simple cleanup for markdown code blocks
            response = response.trim();
            if (response.startsWith("```json")) {
                response = response.substring(7);
            } else if (response.startsWith("```")) {
                response = response.substring(3);
            }
            if (response.endsWith("```")) {
                response = response.substring(0, response.length() - 3);
            }
            
            response = response.trim();

            return objectMapper.readValue(response, new TypeReference<Map<String, String>>() {});

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }
}
