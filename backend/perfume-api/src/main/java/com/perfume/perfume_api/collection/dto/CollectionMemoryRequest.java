package com.perfume.perfume_api.collection.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CollectionMemoryRequest(

        @NotEmpty(
                message = "추가할 추억을 선택해 주세요."
        )
        @Size(
                max = 100,
                message = "추억은 한 번에 최대 100개까지 추가할 수 있습니다."
        )
        List<@NotNull(
                message = "추억 ID는 필수입니다."
        ) UUID> memoryIds

) {
}