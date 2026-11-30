package com.perfume.perfume_api.memory.dto;

import jakarta.validation.constraints.NotNull;

public record MemoryFavoriteRequest(

        @NotNull(message = "즐겨찾기 여부는 필수입니다.")
        Boolean favorite

) {
}