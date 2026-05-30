package com.shivam.finance.scheduler;

import com.shivam.finance.dto.response.AnalyticsSummary;
import com.shivam.finance.model.User;
import com.shivam.finance.repository.UserRepository;
import com.shivam.finance.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.time.YearMonth;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonthlyReportScheduler {

    private final UserRepository userRepository;
    private final AnalyticsService analyticsService;
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    // Runs at 1am on the 1st of every month
    @Scheduled(cron = "0 0 1 1 * *")
    public void sendMonthlyReports() {
        String lastMonth = YearMonth.now().minusMonths(1).toString();
        log.info("Sending monthly reports for: {}", lastMonth);

        List<User> users = userRepository.findAll();
        for (User user : users) {
            try {
                AnalyticsSummary summary = analyticsService.getMonthlySummary(
                        user.getEmail(), lastMonth);
                sendReportEmail(user, summary);
            } catch (Exception e) {
                log.error("Failed to send report to {}: {}", user.getEmail(), e.getMessage());
            }
        }
    }

    private void sendReportEmail(User user, AnalyticsSummary summary) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        Context ctx = new Context();
        ctx.setVariable("name", user.getName());
        ctx.setVariable("summary", summary);

        String html = templateEngine.process("monthly-report", ctx);

        helper.setTo(user.getEmail());
        helper.setSubject("Your Monthly Finance Report — " + summary.getMonth());
        helper.setText(html, true);

        mailSender.send(message);
        log.info("Report sent to {}", user.getEmail());
    }
}
