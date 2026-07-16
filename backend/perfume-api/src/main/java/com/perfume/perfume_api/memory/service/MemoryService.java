package com.perfume.perfume_api.memory.service;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;

import java.util.List;

public interface MemoryService {

    MemoryResponse createMemory(MemoryRequest request);

    List<MemoryResponse> getMemories(String firebaseUid);

}