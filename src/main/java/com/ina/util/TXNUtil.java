package com.ina.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.MapDifference;
import com.google.common.collect.Maps;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import com.ina.transaction.entity.AuditDetails;
import com.ina.transaction.model.audit.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class TXNUtil {

    private TXNUtil() {}

    public static ApiOutContext getApiOutContext(String inputRefId, String code, String inaPayMessages) {
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(inputRefId);
        apiOutContext.setCode(code);
        apiOutContext.setMessage(inaPayMessages);
        apiOutContext.setTimeStamp(String.valueOf(LocalDateTime.now(ZoneId.systemDefault())));
        return apiOutContext;
    }
    public static ApiOutContext getApiOutContext(String inputRefId, String code, InaPayMessages inaPayMessages, String status) {
        String msg = inaPayMessages.get(code);
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(inputRefId);
        apiOutContext.setCode(code);
        apiOutContext.setMessage(msg);
        apiOutContext.setTimeStamp(String.valueOf(LocalDateTime.now(ZoneId.systemDefault())));
        apiOutContext.setStatus(status);
        return apiOutContext;
    }

    public static <T> Changeset getChangeSet(T before, T after) {
        Changeset changeset = Changeset.builder()
                .added(new HashSet<>())
                .removed(new HashSet<>())
                .changed(new HashSet<>())
                .build();

        if (Objects.nonNull(after)) {
            final ObjectMapper objectMapper = new ObjectMapper();

            Map<String, Object> beforeMap = before != null ? objectMapper.convertValue(before, new TypeReference<Map<String, Object>>() {}) : Map.of();
            Map<String, Object> afterMap = objectMapper.convertValue(after, new TypeReference<Map<String, Object>>() {});

            MapDifference<String, Object> difference = Maps.difference(beforeMap, afterMap);

            difference.entriesOnlyOnLeft().forEach((key, value) -> {
                if (!ObjectUtils.isEmpty(value)) {
                    KeyValue removal = new KeyValue();
                    removal.setKey(key);
                    removal.setValue(String.valueOf(value));
                    changeset.getRemoved().add(removal);
                }
            });

            difference.entriesOnlyOnRight().forEach((key, value) -> {
                if (!ObjectUtils.isEmpty(value)) {
                    KeyValue addition = new KeyValue();
                    addition.setKey(key);
                    addition.setValue(String.valueOf(value));
                    changeset.getAdded().add(addition);
                }
            });

            changeSetEntriesDiffering(difference, changeset);
        }
        return changeset;
    }

    private static void changeSetEntriesDiffering(MapDifference<String, Object> difference, Changeset changeset) {
        difference.entriesDiffering().forEach((key, value) -> {
            if (ObjectUtils.isEmpty(value.leftValue()) && !ObjectUtils.isEmpty(value.rightValue())) {
                KeyValue keyValue = new KeyValue();
                keyValue.setKey(key);
                keyValue.setValue(String.valueOf(value.rightValue()));
                changeset.getAdded().add(keyValue);
            } else if (!ObjectUtils.isEmpty(value.leftValue()) && ObjectUtils.isEmpty(value.rightValue())) {
                KeyValue keyValue = new KeyValue();
                keyValue.setKey(key);
                keyValue.setValue(String.valueOf(value.leftValue()));
                changeset.getRemoved().add(keyValue);
            } else {
                KeyBeforeAfter change = new KeyBeforeAfter();
                change.setKey(key);
                change.setBefore(Objects.nonNull(value.leftValue()) ? String.valueOf(value.leftValue()) : "");
                change.setAfter(Objects.nonNull(value.rightValue()) ? String.valueOf(value.rightValue()) : "");
                changeset.getChanged().add(change);
            }
        });
    }

    public static <T> Changeset getChangeSet(T before) {
        if (before == null) {
            return Changeset.builder().added(Collections.emptySet()).build();
        }

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> beforeMap = objectMapper.convertValue(before, new TypeReference<>() {});

        Set<KeyValue> added = beforeMap.entrySet()
                .stream()
                .map(entry -> new KeyValue(entry.getKey(), String.valueOf(entry.getValue())))
                .collect(Collectors.toSet());

        return Changeset.builder().added(added).build();
    }

    public static AuditDetails prepareAuditDetails(Changeset changeSet, UUID auditGivenId, EventType eventType, EventSubType eventSubType, String message) {
        return AuditDetails
                .builder()
                .auditGivenId(auditGivenId)
                .auditMessage(message)
                .eventType(eventType)
                .eventSubType(eventSubType)
                .changeset(changeSet)
                .createdBy(getUserId())
                .createdTs(Timestamp.from(Instant.now()))
                .build();
    }

    public static String getUserId(){
        return ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getClaims().get("sid").toString();
    }
}
