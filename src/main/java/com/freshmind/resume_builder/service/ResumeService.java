package com.freshmind.resume_builder.service;

import com.freshmind.resume_builder.model.Experience;
import com.freshmind.resume_builder.model.Project;
import com.freshmind.resume_builder.model.ResumeRequest;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Service
public class ResumeService {

    private final PdfService pdfService;

    public ResumeService(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    public byte[] generatePdf(ResumeRequest request) {
        String html = buildHtml(request);
        return pdfService.generatePdf(html);
    }

    private String buildHtml(ResumeRequest request) {

        String templateStyle = getTemplateStyle(request.getTemplate());

        StringBuilder html = new StringBuilder();

        html.append("""
            <!DOCTYPE html>
            <html xmlns="http://www.w3.org/1999/xhtml">
            <head>
            <meta charset="UTF-8" />
            <style>
        """);

        html.append(templateStyle);

        html.append("""
                </style>
            </head>
            <body>
        """);

        html.append("<h1>").append(request.getFullName()).append("</h1>");
        html.append("<p>").append(request.getEmail())
                .append(" | ").append(request.getPhone()).append("</p>");

        if (request.getSummary() != null && !request.getSummary().isBlank()) {

            html.append("<div class='section'>")
                    .append("<h2>Professional Summary</h2>")
                    .append("<p>")
                    .append(escapeHtml(request.getSummary()))
                    .append("</p>")
                    .append("</div>");
        }

        // Experiences
        html.append("<h2>Experience</h2>");
        long totalMonths = 0;

        if (request.getExperiences() != null) {
            for (Experience exp : request.getExperiences()) {
                long companyMonths = calculateMonths(exp.getFromDate(), exp.getToDate());
                totalMonths += companyMonths;
                String displayToDate;

                if (exp.getToDate() == null || exp.getToDate().isBlank()) {
                    displayToDate = "Present";
                } else {
                    displayToDate = exp.getToDate();
                }
                html.append("<div class='card'>")
                        .append("<b>").append(exp.getRole()).append("</b> - ")
                        .append(exp.getCompany())
                        .append("<br />")
                        .append("<div class='date-range'>")
                        .append(formatDate(exp.getFromDate()))
                        .append(" - ")
                        .append(exp.getToDate() == null || exp.getToDate().isBlank()
                                ? "Present"
                                : formatDate(exp.getToDate()))
                        .append("</div>")
                        .append("<br />")
                        .append("<span class='duration'>")
                        .append(formatExperience(companyMonths))
                        .append("</span>")
                        .append("<br />")
                        .append("<p>").append(convertToBullets(exp.getDescription())).append("</p>")
                        .append("</div>");
            }
            html.append("<div class='total-exp'>")
                    .append("<strong>Total Experience: ")
                    .append(formatExperience(totalMonths))
                    .append(" </strong>")
                    .append("</div>");
        }

        // Projects
        html.append("<h2>Projects</h2>");
        if (request.getProjects() != null) {
            for (Project proj : request.getProjects()) {
                html.append("<div class='card'>")
                        .append("<b>").append(proj.getTitle()).append("</b>")
                        .append("<p>").append(convertToBullets(proj.getDescription())).append("</p>")
                        .append("</div>");
            }
        }

        html.append("</body></html>");

        return html.toString();
    }

    private String getTemplateStyle(String template) {

        return switch (template == null ? "modern" : template) {

            case "classic" -> """
                body { font-family: Times New Roman; color: black; }
                h2 { border-bottom: 1px solid black; }
                .card { margin-bottom: 10px; }
            """;

            case "executive" -> """
                body { background-color: #1e1e1e; color: white; font-family: Arial; }
                h1, h2 { color: #d4af37; }
                .card { background:#2c2c2c; padding:10px; margin-bottom:10px; }
            """;

            default -> """
                body { font-family: Arial; color: #333; }
                h2 { color:#0072ff; border-bottom:2px solid #0072ff; }
                .card { border-left:4px solid #0072ff; padding:10px; margin-bottom:10px; }
            """;
        };
    }

    private String convertToBullets(String text) {
        if (text == null || text.isBlank()) return "";

        StringBuilder sb = new StringBuilder("<ul>");

        String[] lines = text.split("\\r?\\n");

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                sb.append("<li>")
                        .append(escapeHtml(line.trim()))
                        .append("</li>");
            }
        }

        sb.append("</ul>");
        return sb.toString();
    }

    private long calculateMonths(String from, String to) {

        if (from == null || from.isBlank()) return 0;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        LocalDate startDate = LocalDate.parse(from, formatter);

        LocalDate endDate;

        if (to == null || to.isBlank()) {
            endDate = LocalDate.now(); // Present case
        } else {
            endDate = LocalDate.parse(to, formatter);
        }

        return ChronoUnit.MONTHS.between(startDate, endDate);
    }

    private String escapeHtml(String input) {

        if (input == null) return "";

        // Replace problematic HTML entities manually
        input = input.replace("&rsquo;", "’")
                .replace("&lsquo;", "‘")
                .replace("&ldquo;", "“")
                .replace("&rdquo;", "”")
                .replace("&ndash;", "–")
                .replace("&mdash;", "—")
                .replace("&nbsp;", " ");

        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String formatExperience(long totalMonths) {

        if (totalMonths <= 0) {
            return "0 Months";
        }

        long years = totalMonths / 12;
        long months = totalMonths % 12;

        StringBuilder result = new StringBuilder();

        if (years > 0) {
            result.append(years)
                    .append(years == 1 ? " Year" : " Years");
        }

        if (months > 0) {
            if (years > 0) {
                result.append(" ");
            }
            result.append(months)
                    .append(months == 1 ? " Month" : " Months");
        }

        return result.toString();
    }

    private String formatDate(String date) {

        if (date == null || date.isBlank()) return "Present";

        DateTimeFormatter inputFormatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy");

        DateTimeFormatter outputFormatter =
                DateTimeFormatter.ofPattern("MMM yyyy");

        return LocalDate.parse(date, inputFormatter)
                .format(outputFormatter);
    }
}