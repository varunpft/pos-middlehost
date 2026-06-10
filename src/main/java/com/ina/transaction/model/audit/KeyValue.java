package com.ina.transaction.model.audit;

import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class KeyValue implements Comparable<KeyValue>{
	String key;
	String value;

	@Override
	public int compareTo(@NonNull KeyValue o) {
		return key.compareTo(((KeyValue)o).getKey());
	}

}