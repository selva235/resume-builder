package com.freshmind.resume_builder.generatorImpl;

import com.freshmind.resume_builder.generatorInt.ResumeGenerator;
import com.freshmind.resume_builder.model.ResumeRequest;
import org.springframework.stereotype.Component;

@Component("lead")
public class LeadResumeGenerator implements ResumeGenerator {
    @Override
    public byte[] generate(ResumeRequest request) {
        return null;
    }
}
