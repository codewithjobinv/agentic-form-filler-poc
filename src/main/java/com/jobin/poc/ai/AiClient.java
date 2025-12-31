package com.jobin.poc.ai;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;

public interface AiClient {

    /**
     * Analyzes the form fields and user profile to decide which values to fill.
     *
     * @param profile The user profile data (JSON)
     * @param formFields The list of fields extracted from the browser
     * @return A map where key is the field selector and value is the value to fill
     */
    Map<String, String> mapFields(JsonNode profile, List<Map<String, Object>> formFields);
}
