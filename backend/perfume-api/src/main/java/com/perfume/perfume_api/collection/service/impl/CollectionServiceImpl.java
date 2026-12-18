package com.perfume.perfume_api.collection.service.impl;

import com.perfume.perfume_api.collection.dto.CollectionRequest;
import com.perfume.perfume_api.collection.dto.CollectionMemoryRequest;
import com.perfume.perfume_api.collection.dto.CollectionResponse;
import com.perfume.perfume_api.collection.entity.MemoryCollection;
import com.perfume.perfume_api.collection.repository.CollectionRepository;
import com.perfume.perfume_api.collection.repository.CollectionRepository.CollectionSummary;
import com.perfume.perfume_api.collection.repository.CollectionRepository.CollectionCover;
import com.perfume.perfume_api.collection.service.CollectionService;

import com.perfume.perfume_api.exception.ResourceNotFoundException;
import com.perfume.perfume_api.exception.UserNotFoundException;

import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.memory.repository.MemoryRepository;

import com.perfume.perfume_api.storage.SupabaseStorageService;

import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private static final ZoneId COLLECTION_ZONE =
            ZoneId.of("Asia/Seoul");

    private final CollectionRepository collectionRepository;

    private final MemoryRepository memoryRepository;

    private final UserRepository userRepository;

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    private final SupabaseStorageService storageService;

    // 컬렉션 생성
    @Override
    @Transactional
    public CollectionResponse createCollection(
            CollectionRequest request,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

        MemoryCollection collection =
                MemoryCollection.builder()
                        .user(user)
                        .title(request.title().strip())
                        .description(request.description())
                        .build();

        MemoryCollection saved =
                collectionRepository.saveAndFlush(collection);

        return toResponse(saved);
    }

    // 컬렉션 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<CollectionResponse> getCollections(
            String firebaseUid
    ) {

        User user = findUser(firebaseUid);

        List<MemoryCollection> collections =
                collectionRepository
                        .findAllByUserIdOrderByCreatedAtDescIdDesc(
                                user.getId()
                        );

        return toResponses(collections, user.getId());
    }

    // 컬렉션 상세 조회
    @Override
    @Transactional(readOnly = true)
    public CollectionResponse getCollection(
            UUID id,
            String firebaseUid
    ) {

        User user = findUser(firebaseUid);

        MemoryCollection collection =
                findCollection(id, user.getId());

        return toResponse(collection);
    }

    // 컬렉션 수정
    @Override
    @Transactional
    public CollectionResponse updateCollection(
            UUID id,
            CollectionRequest request,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

        MemoryCollection collection =
                findCollection(id, user.getId());

        collection.setTitle(
                request.title().strip()
        );

        collection.setDescription(
                request.description()
        );

        collectionRepository.flush();

        return toResponse(collection);
    }

    // 컬렉션 삭제
    @Override
    @Transactional
    public void deleteCollection(
            UUID id,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

        MemoryCollection collection =
                findCollection(id, user.getId());

        // 실제 추억은 삭제하지 않고 컬렉션만 삭제
        collectionRepository.delete(collection);
    }

    // 컬렉션에 추억 추가
    @Override
    @Transactional
    public CollectionResponse addMemories(
            UUID id,
            CollectionMemoryRequest request,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

        MemoryCollection collection =
                findCollection(id, user.getId());

        // 중복 요청 ID 제거
        Set<UUID> memoryIds =
                new HashSet<>(request.memoryIds());

        // 요청한 추억 조회 및 소유권 확인
        List<Memory> memories =
                memoryRepository.findAll(
                        (root, query, cb) -> cb.and(
                                root.get("id").in(memoryIds),
                                cb.equal(
                                        root.get("user").get("id"),
                                        user.getId()
                                )
                        )
                );

        // 삭제되었거나 다른 사용자의 추억이 포함된 경우
        if (memories.size() != memoryIds.size()) {

            throw new ResourceNotFoundException(
                    "등록할 추억을 찾을 수 없습니다."
            );
        }

        // 이미 등록된 추억은 중복 추가하지 않음
        boolean changed =
                collection.getMemories().addAll(memories);

        if (changed) {

            collection.setUpdatedAt(Instant.now());

            collectionRepository.flush();
        }

        return toResponse(collection);
    }

    // 컬렉션 내부 추억 목록 조회
    @Override
    @Transactional(readOnly = true)
    public MemoryPageResponse getCollectionMemories(
            UUID id,
            int page,
            int size,
            String firebaseUid
    ) {

        User user = findUser(firebaseUid);

        // 컬렉션 존재 여부 및 소유권 확인
        findCollection(id, user.getId());

        // 페이지 범위 검증
        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "페이지 또는 페이지 크기가 올바르지 않습니다."
            );
        }

        // JPA offset 범위 초과 방지
        if ((long) page * size > Integer.MAX_VALUE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 가능한 페이지 범위를 초과했습니다."
            );
        }

        // 방문 날짜 기준 최신순 정렬
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "visitedAt",
                        "id"
                )
        );

        Specification<Memory> specification =
                (root, query, cb) -> {

                    // 실제 데이터 조회 시 음악 정보 함께 조회
                    // COUNT 쿼리에서는 fetch join 제외
                    if (Memory.class.equals(
                            query.getResultType()
                    )) {

                        root.fetch("song", JoinType.INNER);
                    }

                    // 컬렉션에 연결된 추억인지 확인
                    Subquery<Integer> subquery =
                            query.subquery(Integer.class);

                    Root<MemoryCollection> collectionRoot =
                            subquery.from(MemoryCollection.class);

                    Join<MemoryCollection, Memory> memoryJoin =
                            collectionRoot.join("memories");

                    subquery
                            .select(cb.literal(1))
                            .where(
                                    cb.equal(
                                            collectionRoot.get("id"),
                                            id
                                    ),
                                    cb.equal(
                                            collectionRoot.get("user")
                                                    .get("id"),
                                            user.getId()
                                    ),
                                    cb.equal(
                                            memoryJoin.get("id"),
                                            root.get("id")
                                    )
                            );

                    // 추억 소유권 및 컬렉션 연결 여부 확인
                    return cb.and(

                            cb.equal(
                                    root.get("user").get("id"),
                                    user.getId()
                            ),

                            cb.exists(subquery)
                    );
                };

        Page<MemoryResponse> memoryPage =
                memoryRepository
                        .findAll(specification, pageable)
                        .map(MemoryResponse::from);

        return MemoryPageResponse.from(memoryPage);
    }

    // 컬렉션에서 추억 제외
    @Override
    @Transactional
    public void removeMemory(
            UUID id,
            UUID memoryId,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

        MemoryCollection collection =
                findCollection(id, user.getId());

        boolean removed =
                collection.getMemories()
                        .removeIf(memory ->
                                memory.getId().equals(memoryId)
                        );

        if (!removed) {

            throw new ResourceNotFoundException(
                    "컬렉션에 등록된 추억을 찾을 수 없습니다."
            );
        }

        // 연결 정보만 삭제하고 실제 추억은 유지
        collection.setUpdatedAt(Instant.now());

        collectionRepository.flush();
    }

    // 사용자 조회
    private User findUser(String firebaseUid) {

        return userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);
    }

    // 사용자 잠금 및 회원 탈퇴 여부 확인
    private User lockActiveUser(String firebaseUid) {

        Optional<User> optionalUser =
                userRepository
                        .findByFirebaseUidForUpdate(firebaseUid);

        if (accountDeletionJobRepository
                .existsByFirebaseUid(firebaseUid)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "회원 탈퇴가 진행 중이거나 완료된 계정입니다."
            );
        }

        return optionalUser
                .orElseThrow(UserNotFoundException::new);
    }

    // 컬렉션 조회 및 소유권 확인
    private MemoryCollection findCollection(
            UUID id,
            UUID userId
    ) {

        return collectionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "컬렉션을 찾을 수 없습니다."
                        )
                );
    }

    // 단일 컬렉션 응답 변환
    private CollectionResponse toResponse(
            MemoryCollection collection
    ) {

        return toResponses(
                List.of(collection),
                collection.getUser().getId()
        )
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "컬렉션을 찾을 수 없습니다."
                        )
                );
    }

    // 컬렉션 목록 응답 변환
    private List<CollectionResponse> toResponses(
            List<MemoryCollection> collections,
            UUID userId
    ) {

        if (collections.isEmpty()) {
            return List.of();
        }

        List<UUID> collectionIds =
                collections.stream()
                        .map(MemoryCollection::getId)
                        .toList();

        // 컬렉션별 추억 개수 및 기록 기간 일괄 조회
        Map<UUID, CollectionSummary> summaries =
                collectionRepository
                        .findSummaries(userId, collectionIds)
                        .stream()
                        .collect(Collectors.toMap(
                                CollectionSummary::getCollectionId,
                                Function.identity()
                        ));

        // 컬렉션별 대표 이미지 일괄 조회
        Map<UUID, CollectionCover> covers =
                collectionRepository
                        .findCovers(userId, collectionIds)
                        .stream()
                        .collect(Collectors.toMap(
                                CollectionCover::getCollectionId,
                                Function.identity()
                        ));

        return collections.stream()
                .filter(collection ->
                        summaries.containsKey(collection.getId())
                )
                .map(collection -> {

                    CollectionSummary summary =
                            summaries.get(collection.getId());

                    CollectionCover cover =
                            covers.get(collection.getId());

                    return new CollectionResponse(
                            collection.getId(),
                            collection.getTitle(),
                            collection.getDescription(),
                            summary.getMemoryCount(),
                            toLocalDate(summary.getFirstVisitedAt()),
                            toLocalDate(summary.getLastVisitedAt()),
                            resolveCoverImage(cover),
                            collection.getCreatedAt(),
                            collection.getUpdatedAt()
                    );
                })
                .toList();
    }

    // 대표 이미지 URL 반환
    private String resolveCoverImage(
            CollectionCover cover
    ) {

        if (cover == null) {
            return null;
        }

        if (cover.getObjectPath() != null) {

            return storageService.createSignedUrl(
                    cover.getObjectPath()
            );
        }

        return cover.getAlbumImage();
    }

    // 방문 날짜를 한국 시간 기준으로 변환
    private LocalDate toLocalDate(
            OffsetDateTime visitedAt
    ) {

        if (visitedAt == null) {
            return null;
        }

        return visitedAt
                .atZoneSameInstant(COLLECTION_ZONE)
                .toLocalDate();
    }
}