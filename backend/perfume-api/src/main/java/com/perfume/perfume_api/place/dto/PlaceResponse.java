package com.perfume.perfume_api.place.dto;

public record PlaceResponse(

        String placeId,

        String placeName,

        String address,

        String roadAddress,

        Double latitude,

        Double longitude

) {
}