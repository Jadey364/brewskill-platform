package edu.hcmute.brewskill.identity.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.*;
import java.io.IOException;

public record AccountStatusChange(
        @NotNull @PositiveOrZero @JsonDeserialize(using = VersionDeserializer.class) Long version,
        @NotBlank @Size(max = 500) String reason) {
    public static final class VersionDeserializer extends JsonDeserializer<Long> {
        @Override
        public Long deserialize(JsonParser parser, DeserializationContext context)
                throws IOException {
            if (parser.currentToken() != JsonToken.VALUE_NUMBER_INT)
                throw JsonMappingException.from(parser, "An integral version is required.");
            return parser.getLongValue();
        }
    }
}
