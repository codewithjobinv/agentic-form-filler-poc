package com.jobin.poc.automation;

import com.microsoft.playwright.*;
import java.util.List;

public class DebugInspector {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate("https://aarpn.com/index.php/dummy-application-form/");
            
            System.out.println("Page Title: " + page.title());

            // Listen to console logs from browser
            page.onConsoleMessage(msg -> System.out.println("Browser Log: " + msg.text()));
            
            // Check for frames
            List<Frame> frames = page.frames();
            System.out.println("Frame count: " + frames.size());
            for (Frame f : frames) {
                System.out.println("Frame: " + f.url());
            }

            // Check for inputs
            int inputCount = page.locator("input").count();
            int selectCount = page.locator("select").count();
            int textareaCount = page.locator("textarea").count();
            
            System.out.println("Found inputs: " + inputCount);
            System.out.println("Found selects: " + selectCount);
            System.out.println("Found textareas: " + textareaCount);
            
            // Wait for form to likely load
            try {
                page.waitForSelector("form", new Page.WaitForSelectorOptions().setTimeout(5000));
            } catch (Exception e) {
                System.out.println("No form tag found immediately.");
            }

            // Dump all text to check for DoB
            String content = page.content();
            if (content.contains("Date of Birth")) {
            System.out.println("FOUND 'Date of Birth' in HTML content.");
            // Print the HTML around it
            Object html = page.evaluate("""
                () => {
                    const el = Array.from(document.querySelectorAll('*')).find(e => e.innerText && e.innerText.includes('Date of Birth'));
                    return el ? el.outerHTML : 'Not found in DOM';
                }
            """);
            System.out.println("HTML around 'Date of Birth': " + html);
        } else if (content.contains("DoB")) {
                System.out.println("FOUND 'DoB' in HTML content.");
            } else {
                System.out.println("DID NOT FIND 'Date of Birth' or 'DoB' in HTML content.");
            }

            // Dump all fields with detailed info
            var fields = page.evaluate("""
                () => {
                    // Try to find Ninja Forms labels specifically
                    // Structure: .nf-field-label label
                    
                    const elements = Array.from(document.querySelectorAll('input, select, textarea'));
                    return elements.map(el => {
                        let labelText = 'NO_LABEL';
                        
                        // 1. Try standard labels
                        if (el.labels && el.labels.length > 0) {
                            labelText = el.labels[0].innerText;
                        } 
                        // 2. Try Ninja Forms structure: Parent .nf-field-element -> Sibling .nf-field-label -> label
                        else {
                            const container = el.closest('.nf-field-container');
                            if (container) {
                                const labelEl = container.querySelector('.nf-field-label label');
                                if (labelEl) {
                                    labelText = labelEl.innerText;
                                }
                            }
                        }
                        
                        return {
                            tag: el.tagName,
                            type: el.type,
                            id: el.id,
                            name: el.name,
                            label: labelText,
                            ariaLabel: el.getAttribute('aria-label'),
                            placeholder: el.placeholder,
                            className: el.className,
                            outerHTML: el.outerHTML.substring(0, 100)
                        };
                    });
                }
            """);
            
            System.out.println("Fields: " + ((List)fields).size());
            
            // Filter and print only fields related to Birth
            page.evaluate("""
                () => {
                     const elements = Array.from(document.querySelectorAll('input, select, textarea'));
                     elements.forEach(el => {
                        let labelText = 'NO_LABEL';
                         if (el.labels && el.labels.length > 0) {
                             labelText = el.labels[0].innerText;
                         } else {
                             const container = el.closest('.nf-field-container');
                             if (container) {
                                 const labelEl = container.querySelector('.nf-field-label label');
                                 if (labelEl) {
                                     labelText = labelEl.innerText;
                                 }
                             }
                         }
                         
                         if (labelText.includes('Birth') || labelText.includes('DoB')) {
                             console.log('FOUND BIRTH FIELD: ' + labelText + ' -> ' + el.id);
                         }
                     });
                }
            """);
            
            // Listen to console logs from browser
            page.onConsoleMessage(msg -> System.out.println("Browser Log: " + msg.text()));
            
            // Keep browser open for a moment to process logs
            try { Thread.sleep(2000); } catch (InterruptedException e) {}

            
        }
    }
}
