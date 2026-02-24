package com.freshmind.resume_builder.controller;

import com.freshmind.resume_builder.generatorInt.ResumeGenerator;
import com.freshmind.resume_builder.model.ResumeRequest;
import com.freshmind.resume_builder.service.ResumeFactory;
import com.freshmind.resume_builder.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    private final ResumeService resumeService;

    @Autowired
    private ResumeFactory resumeFactory;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generateResume(@RequestBody ResumeRequest request) {

        ResumeGenerator generator = resumeFactory.getGenerator(request.getExperienceLevel());

        byte[] pdf = generator.generate(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resume.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}