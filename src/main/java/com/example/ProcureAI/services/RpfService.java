package com.example.ProcureAI.services;

import com.example.ProcureAI.DTO.RpfRequest;
import com.example.ProcureAI.LLMs.LLMsService;
import com.example.ProcureAI.models.Rpf;
import com.example.ProcureAI.repositories.RpfRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

@Service
public class RpfService {
    @Autowired
    private LLMsService llMsService;
    @Autowired
    private RpfRepository rpfRepository;
    @Autowired
    private EmailConfigurationService emailConfigurationService;
    @Value("${mail.sender.username}")
    String username;

    public void serveRequest(RpfRequest rpfRequest){
        String vendorsLst;
        String structuredJson;
        String mailText;


        structuredJson = llMsService.service(rpfRequest.getDescription());
        vendorsLst = String.join(", ", rpfRequest.getVendorEmails());

        Rpf rpf = new Rpf(rpfRequest.getDescription(),structuredJson,vendorsLst, LocalDateTime.now());
        Rpf savedRpf = rpfRepository.save(rpf);
        Long rpfId = savedRpf.getRpfId();

        mailText = generateMailText(structuredJson);

        sendMail(mailText, rpfRequest.getVendorEmails(), rpfId);

    }

    private void sendMail(String mailText, String[] vendorsLst, Long rpfId) {
        JavaMailSenderImpl mailSender = emailConfigurationService.mailConfiguration();

        for(String vendorMail:vendorsLst){
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(username); // Must match your username
                message.setTo(vendorMail);
                message.setSubject("Request for Proposal (RFPID - " + rpfId.toString() + ") - Procurement Requirements");
                message.setText(mailText);

                mailSender.send(message);
                System.out.println("Email cleanly delivered to: " + vendorMail);

            } catch (Exception e) {
                System.err.println("Failed to dispatch email: " + e.getMessage());
                throw new RuntimeException("Email delivery failed", e);
            }
        }
    }

    private String generateMailText(String structuredJson) {
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(structuredJson);
            StringBuilder email = new StringBuilder();

            // 1. Subject & Salutation
//            email.append("Subject: Request for Proposal (RFP) - Procurement Requirements\n\n");
            email.append("Hi ,\n\n");
            email.append("We are from ProcureAI. We would like to request a proposal for the following requirements:\n\n");

            JsonNode itemsNode = rootNode.path("items");

            if (itemsNode.isArray() && !itemsNode.isEmpty()) {
                email.append("Required Items:\n");
                int itemIndex = 1;
                for (JsonNode item : itemsNode) {
                    String name = item.path("name").asText("Item");
                    int quantity = item.path("quantity").asInt(0);

                    email.append(itemIndex).append(". ").append(name);
                    if (quantity > 0) {
                        email.append(" (Quantity: ").append(quantity).append(")");
                    }

                    // Dynamically extract specifications without hardcoding "RAM" or "SSD"
                    JsonNode specs = item.path("specifications");
                    if (specs.isObject() && !specs.isEmpty()) {
                        email.append(" - Specs: [");
                        StringBuilder specBuilder = new StringBuilder();
                        specs.fields().forEachRemaining(entry -> {
                            specBuilder.append(entry.getKey()).append(": ").append(entry.getValue().asText()).append(", ");
                        });
                        // Strip the trailing comma and space
                        if (specBuilder.length() > 0) {
                            specBuilder.setLength(specBuilder.length() - 2);
                        }
                        email.append(specBuilder).append("]");
                    }
                    email.append("\n");
                    itemIndex++;
                }
                email.append("\n");
            }

            // 3. Parse Commercial Terms (Ignores fields if null, 0, empty, or absent)
            boolean hasTerms = false;
            StringBuilder termsBlock = new StringBuilder("Commercial Terms & Details:\n");

            // Budget
            int budget = rootNode.path("budget").asInt(0);
            if (budget > 0) {
                termsBlock.append("- Target Budget: Rs.").append(budget).append("\n");
                hasTerms = true;
            }

            // Delivery Days
            int deliveryDays = rootNode.path("deliveryDays").asInt(0);
            if (deliveryDays > 0) {
                termsBlock.append("- Expected Delivery: Within ").append(deliveryDays).append(" days\n");
                hasTerms = true;
            }

            // Payment Terms
            String paymentTerms = rootNode.path("paymentTerms").asText("").trim();
            if (!paymentTerms.isEmpty() && !paymentTerms.equalsIgnoreCase("null")) {
                termsBlock.append("- Payment Terms: ").append(paymentTerms).append("\n");
                hasTerms = true;
            }

            // Warranty
            String warranty = rootNode.path("warranty").asText("").trim();
            if (!warranty.isEmpty() && !warranty.equalsIgnoreCase("null")) {
                termsBlock.append("- Warranty Requirements: ").append(warranty).append("\n");
                hasTerms = true;
            }

            // Additional Requirements Array
            JsonNode additionalReqs = rootNode.path("additionalRequirements");
            if (additionalReqs.isArray() && !additionalReqs.isEmpty()) {
                termsBlock.append("- Additional Requirements:\n");
                for (JsonNode req : additionalReqs) {
                    termsBlock.append("  * ").append(req.asText()).append("\n");
                }
                hasTerms = true;
            }

            // Append the block only if at least one commercial parameter exists
            if (hasTerms) {
                email.append(termsBlock).append("\n");
            }

            // 4. Professional Closing Sign-off
            email.append("Please review these specifications and provide your competitive quotation along with delivery timelines.\n\n");
            email.append("Best Regards,\n");
            email.append("Procurement Team\n");
            email.append("ProcureAI");

            return email.toString();

        }catch (Exception e){
            return "Error processing request: " + e.getMessage();
        }
    }

    public Rpf getRpf(Long rpfId){
        Optional<Rpf> rpf = rpfRepository.findById(rpfId);
        if(rpf.isPresent())
            return rpf.get();
        return null;
    }

    public List<Rpf> getAllRpf() {
        List<Rpf> rpf = rpfRepository.findAll();
        if(rpf.isEmpty())
            return null;
        return rpf;
    }
}
