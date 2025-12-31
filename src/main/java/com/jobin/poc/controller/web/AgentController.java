package com.jobin.poc.controller.web;

import com.jobin.poc.agent.FormAgent;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
public class AgentController {

    private final FormAgent formAgent;

    public AgentController(FormAgent formAgent) {
        this.formAgent = formAgent;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/start")
    public String start(HttpSession session) {
        // Plan
        // Hardcoded URL and profile for now
        // String url = "http://localhost:3000/";
        String url = "https://aarpn.com/index.php/dummy-application-form/";
        var mapping = formAgent.plan(url, "profile.json");
        session.setAttribute("plan", mapping);
        return "redirect:/confirm";
    }

    @GetMapping("/confirm")
    public String confirm(Model model, HttpSession session) {
        @SuppressWarnings("unchecked")
        var plan = (List<Map<String, String>>) session.getAttribute("plan");
        if (plan == null) {
            return "redirect:/";
        }
        model.addAttribute("plan", plan);
        return "confirm";
    }

    @PostMapping("/execute")
    public String execute(@RequestParam Map<String, String> formData, HttpSession session) {
        // formData will contain all form fields, including hidden ones if any.
        // We need to match keys.
        // The form in confirm.html will submit field selectors as keys and values as values.
        
        formAgent.execute(formData);
        session.removeAttribute("plan");
        return "redirect:/success";
    }
    
    @GetMapping("/success")
    public String success() {
        return "success";
    }
}
