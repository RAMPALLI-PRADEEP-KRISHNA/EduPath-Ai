package com.edupath.ai.entity;

/**
 * Assessment categories as defined in EduPath AI Question Bank v3.
 *
 * <ul>
 *   <li>APTITUDE             — timed MCQ with correct answer; tests logical/numerical reasoning</li>
 *   <li>INTEREST             — scenario choice; no correct answer; maps to interest domains</li>
 *   <li>PERSONALITY_RIASEC  — scenario choice; maps to Holland RIASEC dimensions</li>
 *   <li>COMFORT_VS_PERFORMANCE — self-reflection MCQ; detects rote-learning signals</li>
 *   <li>SITUATIONAL          — first-instinct MCQ; real-life decision-making under no pressure</li>
 *   <li>PARENT_PRESSURE      — classification questions; detects external influence level</li>
 * </ul>
 */
public enum QuestionCategory {
    APTITUDE,
    INTEREST,
    PERSONALITY_RIASEC,
    COMFORT_VS_PERFORMANCE,
    SITUATIONAL,
    PARENT_PRESSURE,
    PERSONALITY,
    STUDY_PERFORMANCE,
    MENTAL_READINESS,
    EXTERNAL_INFLUENCE
}
