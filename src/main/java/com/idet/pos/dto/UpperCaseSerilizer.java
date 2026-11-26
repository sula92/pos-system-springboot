package com.idet.pos.dto;

import com.fasterxml.jackson.databind.JsonSerializer;

public class UpperCaseSerilizer extends JsonSerializer<String> {
    @Override
    public void serialize(String value, com.fasterxml.jackson.core.JsonGenerator gen, com.fasterxml.jackson.databind.SerializerProvider serializers) throws java.io.IOException {
        if (value != null) {
            gen.writeString(value.toUpperCase());
        } else {
            gen.writeNull();
        }
    }
}
