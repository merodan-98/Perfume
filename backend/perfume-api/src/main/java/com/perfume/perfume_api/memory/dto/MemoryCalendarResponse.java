package com.perfume.perfume_api.memory.dto;

import java.time.LocalDate;

public record MemoryCalendarResponse(

        LocalDate date,

        long memoryCount

) {
}