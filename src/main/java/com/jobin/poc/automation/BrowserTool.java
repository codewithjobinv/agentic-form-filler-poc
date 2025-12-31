package com.jobin.poc.automation;


import java.util.List;
import java.util.Map;

public interface BrowserTool {

    void open(String url);

    List<Map<String, Object>> extractFields();

    void fillField(String selector, String value);
}
