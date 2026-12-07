package com.ccms.service;

import com.ccms.ai.GeminiRequest;
import com.ccms.ai.GeminiResponse;

public interface AIService {

    GeminiResponse classifyComplaint(GeminiRequest request);
}
