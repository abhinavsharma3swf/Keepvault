package category;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Category(
        UUID uid,
        String name,
        OffsetDateTime createdAt
){}

//We are using a Java record because it is
// immutable and automatically provides a
// constructor, accessors, equals(), hashCode() and toString().
