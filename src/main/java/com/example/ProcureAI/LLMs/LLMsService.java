package com.example.ProcureAI.LLMs;

import com.example.ProcureAI.DTO.RpfRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class LLMsService {

    private final WebClient webClient;

    public LLMsService(WebClient.Builder webClientbuilder) {
        this.webClient = webClientbuilder.build();
    }

    @Value("${gemini.api.url}")
    private String geminiApiUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public String service(String description){
        String prompt = buildPrompt(description);

        String response = webClientCommonPostPromptLogic(prompt);

        return extractResponseContent(response);
    }

    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        }catch(Exception e){
            return "Error processing request: " + e.getMessage();
        }
    }

    private String buildPrompt(String description) {
        StringBuilder sb = new StringBuilder();
        sb.append("Natural Language → Structured RFP JSON.\n" +
                "You are an AI procurement assistant.\n" +
                "\n" +
                "Extract procurement requirements from the user input and return ONLY valid JSON.\n" +
                "\n" +
                "Rules:\n" +
                "- Return ONLY JSON.\n" +
                "- Do not include markdown.\n" +
                "- Do not include explanations.\n" +
                "- If information is missing, use null.\n" +
                "- Keep numeric values as numbers.\n" +
                "- Extract all items separately.\n" +
                "\n" +
                "Required JSON Structure:\n" +
                "{\n" +
                "  \"items\": [\n" +
                "    {\n" +
                "      \"name\": \"\",\n" +
                "      \"quantity\": 0,\n" +
                "      \"specifications\": {}\n" +
                "    }\n" +
                "  ],\n" +
                "  \"budget\": 0,\n" +
                "  \"deliveryDays\": 0,\n" +
                "  \"paymentTerms\": \"\",\n" +
                "  \"warranty\": \"\",\n" +
                "  \"additionalRequirements\": []\n" +
                "}\n" +
                "\n");

        sb.append("User Input: \n" + description);

        return sb.toString();
    }

    public String rpfResponseComparison(String structuredReq, HashMap<String, String> responsesFromVendors) {
        String comparisonPrompt = buildComparisonPrompt(structuredReq, responsesFromVendors);
        String response = webClientCommonPostPromptLogic(comparisonPrompt);

        return extractResponseContent(response);
    }

    private String buildComparisonPrompt(String structuredReq, HashMap<String, String> responsesFromVendors) {
        StringBuilder comparePrompt = new StringBuilder();

        comparePrompt.append("You are an expert Enterprise Procurement Analyst and Strategic Sourcing Agent. ")
                .append("Your task is to conduct a rigorous comparison of incoming vendor proposals against our target requirements. ")
                .append("You must analyze these proposals from 4 critical perspectives: Quality, Quantity, Service Terms, and Online Vendor Reputation.\n\n");

        // 2. Inject the Structured Target Requirements
        comparePrompt.append("=========================================\n")
                .append("1. OUR TARGET PROCUREMENT REQUIREMENTS (JSON)\n")
                .append("=========================================\n")
                .append("Evaluate all vendor submissions against these exact baseline targets:\n\n")
                .append(structuredReq).append("\n\n");

        // 3. Inject the Clean, Parsed Vendor Data
        comparePrompt.append("=========================================\n")
                .append("2. SUBMITTED VENDOR QUOTATIONS\n")
                .append("=========================================\n")
                .append("Here are the direct responses extracted from our email inbox:\n\n");

        responsesFromVendors.forEach((email, body) -> {
            comparePrompt.append("### VENDOR EMAIL: ").append(email).append("\n")
                    .append("PROPOSAL TEXT:\n")
                    .append(body).append("\n")
                    .append("-----------------------------------------\n");
        });

        // 4. Inject Strict Analytical Instructions & Guardrails
        comparePrompt.append("\n=========================================\n")
                .append("3. EVALUATION INSTRUCTIONS\n")
                .append("=========================================\n")
                .append("Analyze the data above and formulate a comprehensive procurement verdict based on:\n")
                .append("- QUANTITY & SPECS: Do they precisely match or exceed the requested criteria?\n")
                .append("- VALUE & QUALITY: Cross-reference their pricing against our budget parameters. Is the price realistic for the quality described?\n")
                .append("- SERVICE & DELIVERY: Evaluate their delivery speed and payment flexibility terms.\n")
                .append("- ONLINE FEEDBACK & REPUTATION: Based on your pre-trained market knowledge, look up public sentiment, business integrity records, or general corporate reliability for these vendors or domains (e.g., standard Google/Gmail spaces vs corporate domains like MRI Software) to flag risk factors.\n\n")

                .append("CRITICAL REQUIREMENT:\n")
                .append("You must deliver a definitive, data-backed final recommendation naming the single BEST vendor. ")
                .append("Provide explicit, itemized proof of why this vendor outcompetes the other submissions. ")
                .append("Format your final output beautifully in Markdown with sections, bold headers, and comparison bullet points so it is highly scannable for corporate executives.");

        return comparePrompt.toString();
    }

    /* Common method to post, just prompt differs based on the requirements */
    private String webClientCommonPostPromptLogic(String prompt){
        Map<String, Object> requestBody = Map.of("contents", new Object[]{Map.of("parts", new Object[]{Map.of("text",prompt)})});

        String response = webClient.post()
                .uri(geminiApiUrl)
                .header("Content-Type","application/json")
                .header("X-goog-api-key",geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        return response;
    }
}
