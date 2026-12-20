package com.airtribe.library.observer;

import java.time.LocalDateTime;

public record LibraryEvent(String type, String description, LocalDateTime occurredAt) { }
