package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Getter
@NoArgsConstructor
public class MemoryRequest {

    @NotBlank(message = "노래 제공자 ID는 필수입니다.")
    private String providerSongId;

    @NotNull(message = "노래 제공자는 필수입니다.")
    private MusicProvider provider;

    @NotBlank(message = "노래 제목은 필수입니다.")
    private String title;

    @NotBlank(message = "가수명은 필수입니다.")
    private String artist;

    private String album;

    private String albumImage;

    private String previewUrl;

    private Integer duration;

    @NotBlank(message = "메모는 필수입니다.")
    @Size(max = 5000, message = "메모는 5000자 이하로 작성해야 합니다.")
    private String memo;

    @NotBlank(message = "장소명은 필수입니다.")
    @Size(max = 255, message = "장소명은 255자 이하로 작성해야 합니다.")
    private String placeName;

    private String address;

    @NotNull(message = "위도는 필수입니다.")
    @DecimalMin(value = "-90.0", message = "위도는 -90 이상이어야 합니다.")
    @DecimalMax(value = "90.0", message = "위도는 90 이하여야 합니다.")
    private Double latitude;

    @NotNull(message = "경도는 필수입니다.")
    @DecimalMin(value = "-180.0", message = "경도는 -180 이상이어야 합니다.")
    @DecimalMax(value = "180.0", message = "경도는 180 이하여야 합니다.")
    private Double longitude;

    @NotNull(message = "추억 날짜는 필수입니다.")
    @PastOrPresent(message = "추억 날짜는 미래일 수 없습니다.")
    private OffsetDateTime visitedAt;
}