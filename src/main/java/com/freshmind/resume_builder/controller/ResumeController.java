package com.freshmind.resume_builder.controller;

import com.freshmind.resume_builder.model.ResumeRequest;
import com.freshmind.resume_builder.service.ResumeService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generate(@RequestBody ResumeRequest request) {

        byte[] pdf = resumeService.generatePdf(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Resume.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}