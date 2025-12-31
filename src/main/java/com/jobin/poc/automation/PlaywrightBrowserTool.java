package com.jobin.poc.automation;

import com.microsoft.playwright.*;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class PlaywrightBrowserTool implements BrowserTool {

    private Playwright playwright;
    private Browser browser;
    private Page page;

    @Override
    public void open(String url) {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(true) // IMPORTANT: Match DebugInspector
            );

            BrowserContext context = browser.newContext();
            page = context.newPage();
            
            // Listen to console logs
            page.onConsoleMessage(msg -> System.out.println("Browser Console: " + msg.text()));

            page.navigate(url);
        System.out.println("Opened browser at: " + url);
        try {
            page.waitForSelector("form", new Page.WaitForSelectorOptions().setTimeout(5000));
        } catch (Exception e) {
            System.out.println("No form tag found or timeout.");
        }
    }

    @Override
    public List<Map<String, Object>> extractFields() {
        if (page == null) {
            throw new IllegalStateException("Browser page not initialized");
        }

        System.out.println("Extracting form fields using Playwright...");

        List<Map<String, Object>> fields = (List<Map<String, Object>>) page.evaluate("""
            () => {
              const elements = Array.from(
                document.querySelectorAll('input, select, textarea')
              );
              
              console.log('JS: Found ' + elements.length + ' elements');

              return elements.map(el => {
                let label = '';
                
                // 1. Try standard labels
                if (el.labels && el.labels.length > 0) {
                  label = el.labels[0].innerText;
                }
                // 2. Try Ninja Forms structure (and generic container search)
                else {
                    const container = el.closest('.nf-field-container, .form-group, .field-wrapper');
                    if (container) {
                        const labelEl = container.querySelector('label');
                        if (labelEl) {
                            label = labelEl.innerText;
                        }
                    }
                }
                
                // 3. Fallback to aria-label or placeholder
                if (!label || label.trim() === '') {
                    if (el.getAttribute('aria-label')) {
                        label = el.getAttribute('aria-label');
                    } else if (el.placeholder) {
                        label = el.placeholder;
                    }
                }

                let selector = '';
                if (el.id) {
                  selector = '#' + el.id;
                } else if (el.name) {
                  selector = '[name="' + el.name + '"]';
                }

                return {
                  tag: el.tagName.toLowerCase(),
                  type: el.type || '',
                  name: el.name || '',
                  id: el.id || '',
                  placeholder: el.placeholder || '',
                  label: label ? label.trim() : 'NO_LABEL',
                  required: el.required || false,
                  readonly: el.readOnly || false,
                  selector: selector
                };
              });
            }
        """);
        
        System.out.println("DEBUG: Extracted " + fields.size() + " fields.");
         for (Map<String, Object> field : fields) {
             String label = (String) field.get("label");
             String selector = (String) field.get("selector");
             String type = (String) field.get("type");
             System.out.println("DEBUG: Field: " + selector + " (" + type + ") -> " + label);
         }
         
         return fields;
    }

    @Override
    public void fillField(String selector, String value) {
        if (page == null) {
            throw new IllegalStateException("Browser page not initialized");
        }

        if ("click".equalsIgnoreCase(value)) {
            page.click(selector);
            System.out.println("Clicked " + selector);
        } else if ("true".equalsIgnoreCase(value)) {
            page.check(selector);
            System.out.println("Checked " + selector);
        } else if ("false".equalsIgnoreCase(value)) {
            page.uncheck(selector);
            System.out.println("Unchecked " + selector);
        } else {
            try {
                // Check tag and readonly status
                Map<String, Object> props = (Map<String, Object>) page.evalOnSelector(selector, """
                    el => ({
                        tagName: el.tagName.toLowerCase(),
                        readonly: el.readOnly,
                        type: el.type
                    })
                """);
                
                String tagName = (String) props.get("tagName");
                boolean isReadOnly = (Boolean) props.get("readonly");
                
                if ("select".equals(tagName)) {
                    page.selectOption(selector, value);
                    System.out.println("Selected option " + value + " in " + selector);
                } else {
                    if (isReadOnly) {
                        // Handle readonly fields (like date pickers) by forcing value via JS
                        System.out.println("Field " + selector + " is readonly. Setting value via JS.");
                        page.evalOnSelector(selector, "(el, val) => el.value = val", value);
                        // Trigger events that might be needed
                        page.evalOnSelector(selector, "el => { el.dispatchEvent(new Event('input', {bubbles: true})); el.dispatchEvent(new Event('change', {bubbles: true})); }");
                    } else {
                        page.fill(selector, value);
                        System.out.println("Filled " + selector + " with: " + value);
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to fill/select " + selector + ": " + e.getMessage());
            }
        }
    }
}