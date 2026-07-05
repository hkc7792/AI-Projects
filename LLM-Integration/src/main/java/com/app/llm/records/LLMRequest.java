package com.app.llm.records;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LLMRequest {

    public record TravelRequest( String city, String country){}

    // Request POJO — carries the values for the template placeholders
    public record ResumeRequest(
            String profession,

            @JsonProperty("yoe")
            int yearsOfExperience,

            String companyType,

            String jobRole
    ) {}
}
