package com.freshmind.resume_builder.service;

import com.freshmind.resume_builder.generatorInt.ResumeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ResumeFactory {

    @Autowired
    private Map<String, ResumeGenerator> generators;

    public ResumeGenerator getGenerator(String level) {
        return generators.get(level);
    }
}
