package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class MemorySearchRequest {

    // 음악, 장소, 메모 검색
    @Size(
            max = 100,
            message = "검색어는 100자 이하여야 합니다."
    )
    private String keyword;

    // 음악 제공자
    private MusicProvider provider;

    // 음악 제공자 ID
    @Size(
            max = 255,
            message = "음악 제공자 ID는 255자 이하여야 합니다."
    )
    private String providerSongId;

    // 장소명 필터
    @Size(
            max = 255,
            message = "장소명은 255자 이하여야 합니다."
    )
    private String placeName;

    // 주소 필터
    @Size(
            max = 1000,
            message = "주소는 1000자 이하여야 합니다."
    )
    private String address;

    // 방문 시작 날짜
    @DateTimeFormat(
            iso = DateTimeFormat.ISO.DATE
    )
    private LocalDate startDate;

    // 방문 종료 날짜
    @DateTimeFormat(
            iso = DateTimeFormat.ISO.DATE
    )
    private LocalDate endDate;

    // 즐겨찾기 여부
    private Boolean favorite;

    // 사진 존재 여부
    private Boolean hasPhoto;

    // 정렬 기준
    @Pattern(
            regexp = "visitedDesc|visitedAsc|createdDesc|createdAsc",
            message = "지원하지 않는 정렬 방식입니다."
    )
    private String sort = "visitedDesc";

    // 페이지 번호 (0부터 시작)
    @Min(
            value = 0,
            message = "페이지 번호는 0 이상이어야 합니다."
    )
    private int page = 0;

    // 페이지당 조회 개수
    @Min(
            value = 1,
            message = "조회 개수는 1 이상이어야 합니다."
    )
    @Max(
            value = 100,
            message = "조회 개수는 100 이하여야 합니다."
    )
    private int size = 20;
}