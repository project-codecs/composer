package com.codex.composer.util;

//? if <=1.21.4 {
import com.codex.composer.api.v1.util.data.ComposerCompound;
import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ComposerCompoundTest {
    record Entry(String name) implements ComposerCompound.NbtSerializable<Entry> {
        @Override
        public NbtCompound writeNbt(NbtCompound tag) {
            tag.putString("name", name);
            return tag;
        }

        static Entry read(NbtCompound tag) {
            return new Entry(tag.getString("name"));
        }
    }

    @Test
    void listAndMapRoundTrip() {
        ComposerCompound nbt = new ComposerCompound();
        List<Entry> list = List.of(new Entry("a"), new Entry("b"));
        Map<String, Entry> map = Map.of("key", new Entry("c"));
        nbt.putList("list", list);
        nbt.putMap("map", map);

        assertEquals(list, nbt.getList("list", Entry::read));
        assertEquals(map, nbt.getMap("map", Entry::read));
    }

    @Test
    void absentKeys() {
        ComposerCompound nbt = new ComposerCompound();
        assertTrue(nbt.getListOrDefault("none", Entry::read).isEmpty());
        assertTrue(nbt.getOptional("none", Entry::read).isEmpty());
    }
}
//? }
