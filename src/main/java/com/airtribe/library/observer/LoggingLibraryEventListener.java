package com.airtribe.library.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingLibraryEventListener implements LibraryEventListener {
    private static final Logger logger = LoggerFactory.getLogger(LoggingLibraryEventListener.class);

    @Override
    public void onLibraryEvent(LibraryEvent event) {
        logger.info("Library event [{}]: {} at {}", event.type(), event.description(), event.occurredAt());
    }
}
