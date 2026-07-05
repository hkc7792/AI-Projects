package com.app.llm.records;

import java.util.List;

public class LLMResponse {

    // Response POJO — the shape we want the LLM's resume mapped into
    public record ResumeResponse(
            String fullNamePlaceholder,   // e.g. "[Your Name]" if LLM doesn't know actual name
            String professionalSummary,
            List<String> keySkills,
            List<ExperienceEntry> workExperience,
            String education
    ) {
        public record ExperienceEntry(String title, String company, String duration, List<String> highlights) {}
    }
}
