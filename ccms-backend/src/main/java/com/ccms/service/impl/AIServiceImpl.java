package com.ccms.service.impl;

import com.ccms.ai.GeminiRequest;
import com.ccms.ai.GeminiResponse;
import com.ccms.ai.GeminiService;
import com.ccms.service.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final GeminiService geminiService;

    @Override
    public GeminiResponse classifyComplaint(GeminiRequest request) {

        return geminiService.classifyComplaint(request);
    }
}
