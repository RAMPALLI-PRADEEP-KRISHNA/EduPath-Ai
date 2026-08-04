package com.edupath.ai.entity;

/**
 * v3 question bank response types.
 *
 * <ul>
 *   <li>MCQ_SINGLE      — single-choice MCQ with one correct answer (Aptitude); timing applies</li>
 *   <li>SCENARIO_CHOICE — scenario-based choice, no single correct answer (Interest, Personality RIASEC,
 *                          Comfort vs Performance, Situational, Parent Pressure);
 *                          each option carries domain/signal metadata</li>
 *   <li>SINGLE_CHOICE   — legacy alias kept for database backwards-compatibility</li>
 * </ul>
 */
public enum QuestionType {
    MCQ_SINGLE,
    SCENARIO_CHOICE,
    SINGLE_CHOICE,
    FORCED_CHOICE_PAIRWISE
}