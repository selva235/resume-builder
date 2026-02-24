package com.freshmind.resume_builder.generatorImpl;

import com.freshmind.resume_builder.generatorInt.ResumeGenerator;
import com.freshmind.resume_builder.model.ResumeRequest;
import org.springframework.stereotype.Component;

@Component("fresher")
public class FresherResumeGenerator implements ResumeGenerator {

    @Override
    public byte[] generate(ResumeRequest request) {
        // Build fresher PDF

        return null;
    }
}
