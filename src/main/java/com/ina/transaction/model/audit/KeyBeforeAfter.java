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
public class KeyBeforeAfter implements Comparable<KeyBeforeAfter> {
	String key;
	String before;
	String after;

	@Override
	public int compareTo(@NonNull KeyBeforeAfter o) {
		return key.compareTo(((KeyBeforeAfter)o).getKey());
	}

}