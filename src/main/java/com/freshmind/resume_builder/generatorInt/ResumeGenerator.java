package com.freshmind.resume_builder.generatorInt;

import com.freshmind.resume_builder.model.ResumeRequest;

public interface ResumeGenerator {
    byte[] generate(ResumeRequest request);
}
