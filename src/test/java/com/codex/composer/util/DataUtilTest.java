package com.codex.composer.util;

import com.codex.composer.api.v1.util.data.IdentifierMap;
import com.codex.composer.api.v1.util.data.IntClamper;
import com.codex.composer.api.v1.util.data.JsonUtils;
import com.codex.composer.api.v1.util.misc.ColorUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataUtilTest {
    @Test
    void colorChannelOrder() {
        assertEquals(0x44112233, ColorUtil.argb(0x11, 0x22, 0x33, 0x44));
        assertEquals(0x11223344, ColorUtil.rgba(0x11, 0x22, 0x33, 0x44));
    }

    @Test
    void clamperClamps() {
        IntClamper<Void> clamper = new IntClamper<>(0, 10);
        assertEquals(0, clamper.get(-5).build());
        assertEquals(10, clamper.get(15).build());
        assertEquals(7, clamper.get(7).build());
    }

    @Test
    void randomizedIntStaysInRange() {
        var value = new IntClamper<Void>(0, 10).get(100, -3, 3);
        for (int i = 0; i < 100; i++) {
            int built = value.build();
            assertTrue(built >= 97 && built < 103, "out of range: " + built);
        }
    }

    @Test
    void jsonFallsBackOnMissingOrWrongType() {
        JsonObject json = JsonParser.parseString("{\"n\": 3, \"s\": \"x\", \"list\": [\"a\", 1, \"b\"]}").getAsJsonObject();
        assertEquals(3, JsonUtils.getInt(json, "n"));
        assertEquals(9, JsonUtils.getInt(json, "s", 9));
        assertEquals("d", JsonUtils.getStr(json, "n", "d"));
        assertFalse(JsonUtils.getBool(json, "missing"));
        assertEquals(List.of("a", "b"), JsonUtils.asStringList(json.get("list")));
        assertEquals(List.of("x"), JsonUtils.asStringList(json.get("s")));
    }

    @Test
    void identifierMapRegistersEveryEntry() {
        IdentifierMap<Integer> map = new IdentifierMap<>();
        Identifier id = Identifier.of("test", "a");
        map.put(id, 1);
        List<Identifier> seen = new ArrayList<>();
        map.registerTo((key, value) -> seen.add(key));
        assertEquals(List.of(id), seen);
    }
}
