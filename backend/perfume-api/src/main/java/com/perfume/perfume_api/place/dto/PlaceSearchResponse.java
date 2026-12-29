package com.perfume.perfume_api.place.dto;

import java.util.List;

public record PlaceSearchResponse(

        List<PlaceResponse> content,

        int page,

        int size,

        int totalElements,

        int pageableElements,

        boolean hasNext

) {
}