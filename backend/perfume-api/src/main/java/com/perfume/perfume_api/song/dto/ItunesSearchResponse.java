package com.perfume.perfume_api.song.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ItunesSearchResponse {

    private Integer resultCount;

    private List<ItunesTrack> results;

}