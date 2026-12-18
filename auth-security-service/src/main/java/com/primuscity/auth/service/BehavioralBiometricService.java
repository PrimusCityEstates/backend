package com.primuscity.auth.service;

import org.springframework.stereotype.Service;
import java.util.List;

public record BehavioralData(
    List<Long> keystrokeDwellTimesMs,   // Time key was held down
    List<Long> keystrokeFlightTimesMs,  // Time between keystrokes
    double mouseLinearityScore,         // 0.0 = curved human mouse, 1.0 = instant bot straight line
    long loginDurationMs,
    String clientIpAddress
) {}

public record BiometricAnalysisResult(
    double riskScore,
    boolean isBotDetected,
    boolean requiresMfa,
    String actionRecommendation
) {}

@Service
public class BehavioralBiometricService {

    public BiometricAnalysisResult evaluateLoginBehavior(BehavioralData data) {
        double riskScore = 0.0;

        // 1. Keystroke Dwell Time Variance Analysis
        if (data.keystrokeDwellTimesMs() != null && !data.keystrokeDwellTimesMs().isEmpty()) {
            double averageDwell = data.keystrokeDwellTimesMs().stream().mapToLong(Long::longValue).average().orElse(100.0);
            double variance = data.keystrokeDwellTimesMs().stream().mapToDouble(d -> Math.pow(d - averageDwell, 2)).average().orElse(0.0);

            // Bots exhibit unnatural zero variance (exact identical millisecond timing)
            if (variance < 2.5) {
                riskScore += 0.45; // High bot probability
            }
        }

        // 2. Typing Speed & Flight Time Analysis
        if (data.keystrokeFlightTimesMs() != null && !data.keystrokeFlightTimesMs().isEmpty()) {
            double averageFlight = data.keystrokeFlightTimesMs().stream().mapToLong(Long::longValue).average().orElse(150.0);
            if (averageFlight < 15.0) { // Unhuman typing speed (> 1000 WPM script execution)
                riskScore += 0.40;
            }
        }

        // 3. Mouse Movement Linearity
        if (data.mouseLinearityScore() > 0.95) { // Perfect robotic straight line
            riskScore += 0.20;
        }

        boolean isBot = riskScore >= 0.75;
        boolean requiresMfa = riskScore >= 0.40 && riskScore < 0.75;

        String action = isBot ? "BLOCK_MASS_GHOST_REGISTRATION" : (requiresMfa ? "CHALLENGE_WITH_MFA" : "ALLOW_AUTHENTICATION");

        return new BiometricAnalysisResult(riskScore, isBot, requiresMfa, action);
    }
}
