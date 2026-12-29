package com.perfume.perfume_api.place.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KakaoPlaceResponse(

        Meta meta,

        List<Document> documents

) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Meta(

            @JsonProperty("total_count")
            Integer totalCount,

            @JsonProperty("pageable_count")
            Integer pageableCount,

            @JsonProperty("is_end")
            Boolean end

    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Document(

            String id,

            @JsonProperty("place_name")
            String placeName,

            @JsonProperty("address_name")
            String address,

            @JsonProperty("road_address_name")
            String roadAddress,

            String x,

            String y

    ) {
    }
}