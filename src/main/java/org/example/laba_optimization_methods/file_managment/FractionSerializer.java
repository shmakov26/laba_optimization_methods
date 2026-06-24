package org.example.laba_optimization_methods.file_managment;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.example.laba_optimization_methods.types.Fraction;

import java.io.IOException;
import java.math.BigInteger;

public class FractionSerializer extends JsonSerializer<Fraction> {
    @Override
    public void serialize(Fraction value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value.getDenominator().compareTo(BigInteger.ONE) == 0) {
            gen.writeString(value.getNumerator() + "");
        } else {
            gen.writeString(value.getNumerator() + "/" + value.getDenominator());
        }
    }
}

