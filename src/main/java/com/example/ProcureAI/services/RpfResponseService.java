package com.example.ProcureAI.services;

import com.example.ProcureAI.LLMs.LLMsService;
import com.example.ProcureAI.models.Rpf;
import com.example.ProcureAI.models.RpfComparison;
import com.example.ProcureAI.repositories.RpfComparisonRepository;
import com.example.ProcureAI.repositories.RpfRepository;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.SubjectTerm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class RpfResponseService {
    @Autowired
    private RpfComparisonRepository rpfComparisonRepository;
    @Autowired
    private EmailReaderService emailReaderService;
    @Autowired
    private LLMsService llMsService;
    @Autowired
    private RpfRepository rpfRepository;

    public String getOrGenerateComparison(Long rpfId){
        // 1. Check DB once, return if present
        Optional<RpfComparison> cachedComparison = rpfComparisonRepository.findByRpfId(rpfId);
        if (cachedComparison.isPresent())
            return cachedComparison.get().getComparisonOutput();
        else{
            /* Email Reader and stores responses from different vendors for comparison */
            HashMap<String, String> responsesFromVendors = emailReaderService.emailReader(rpfId);
            if(responsesFromVendors.isEmpty()) {
                System.out.println("**** in ryt block ****");
                return "No vendor responses received yet for RFP #" + rpfId;
            }
            else{
                /* Now pass responses to Gemini API compare and it should give final verdict */
                Optional<Rpf> structuredRequirement = rpfRepository.findById(rpfId);
                if(structuredRequirement.isPresent()){
                    Set<String> allKeys = responsesFromVendors.keySet();
                    String compareResponse = llMsService.rpfResponseComparison(structuredRequirement.get().getStructuredJson(),responsesFromVendors);
                    RpfComparison rpfComparison = new RpfComparison(rpfId, allKeys.toString(), compareResponse, LocalDateTime.now());
                    rpfComparisonRepository.save(rpfComparison);
                    return compareResponse;
                }
            }
        }
        return "";
    }
}
