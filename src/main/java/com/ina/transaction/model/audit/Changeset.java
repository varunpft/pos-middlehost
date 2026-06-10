package com.ina.transaction.model.audit;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Changeset {
    Set<KeyValue> removed;
    Set<KeyValue> added;
    Set<KeyBeforeAfter> changed;
}