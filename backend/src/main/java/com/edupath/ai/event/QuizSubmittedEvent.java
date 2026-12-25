package com.edupath.ai.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class QuizSubmittedEvent extends ApplicationEvent {
    private final Long sessionId;

    public QuizSubmittedEvent(Object source, Long sessionId) {
        super(source);
        this.sessionId = sessionId;
    }
}
