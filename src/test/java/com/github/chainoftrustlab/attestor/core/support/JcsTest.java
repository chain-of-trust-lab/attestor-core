package com.github.chainoftrustlab.attestor.core.support;

import com.github.chainoftrustlab.acapy.testing.Data;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.BDDAssertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("UT. JcsTest.")
class JcsTest {
    @DisplayName("T1. GIVEN the published Image published example, WHEN digest, THEN it is the link the Deployment authorized example names")
    @Test
    void test1() {
        // given
        var published = Data.json("support/JcsTest/image-published.json");
        var authorized = Data.json("support/JcsTest/deployment-authorized.json");

        // when
        var actual = Jcs.digest(published);

        // then
        then(actual).isEqualTo(authorized.at("/credentialSubject/previousCredential/credentialDigest").asText());
    }

    @DisplayName("T2. WHEN canonical")
    @ParameterizedTest(name = "{displayName}. {index}. {0}")
    @MethodSource
    void test2(String name, String json, String expected) {
        // when
        var actual = Jcs.canonical(Data.parse(json));

        // then
        then(actual).isEqualTo(expected);
    }

    private static Stream<Arguments> test2() {
        return Stream.of(
                Arguments.of("members sorted, no whitespace", "{ \"b\": 1, \"a\": [true, null] }", "{\"a\":[true,null],\"b\":1}"),
                Arguments.of("nested objects sorted too", "{\"z\": {\"y\": \"1\", \"x\": \"2\"}}", "{\"z\":{\"x\":\"2\",\"y\":\"1\"}}"),
                Arguments.of("UTF-16 order: upper case first", "{\"a\": 1, \"B\": 2}", "{\"B\":2,\"a\":1}"),
                Arguments.of("short escapes", "\"q\\\" b\\\\ n\\n t\\t\"", "\"q\\\" b\\\\ n\\n t\\t\""),
                Arguments.of("other controls in lowercase hex", "\"\\u001F\"", "\"\\u001f\""),
                Arguments.of("slash and non-ASCII as they are", "\"a/b é \\u20ac\"", "\"a/b é €\"")
        );
    }

    @DisplayName("T3. GIVEN a decimal number, WHEN canonical, THEN fails: credentials hold none")
    @Test
    void test3() {
        // given
        var json = Data.parse("{\"a\": 1.5}");

        // when
        var actual = catchThrowableOfType(Fail.class, () -> Jcs.canonical(json));

        // then
        then(actual).hasMessage(Fail.ofNotCanonical("1.5").getMessage());
    }
}
