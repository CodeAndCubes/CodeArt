package com.mrleonardos.codeart.internal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.mrleonardos.codeart.api.ArtDefinition;
import com.mrleonardos.codeart.api.ArtEntry;
import com.mrleonardos.codeart.api.ArtFormat;
import com.mrleonardos.codeart.api.ArtRecord;
import com.mrleonardos.codeart.api.ArtStore;
import com.mrleonardos.codecore.api.asset.AssetRef;
import com.mrleonardos.codecore.api.asset.Sha256;

class ArtStoreAssetSourceTest {

    private static final byte[] IMAGE = { 1, 2, 3, 4 };
    private static final String HASH = Sha256.hex(IMAGE);

    @Test
    @DisplayName("доставке видны только готовые арты, с хэшем и размером из определения")
    void onlyReadyArtsArePublished() throws IOException {
        ArtDefinition poster = new ArtDefinition("poster", 2, 1, ArtFormat.PNG, HASH, IMAGE.length, 32, 16, 1, null);
        AtomicReference<ArtStore> store = new AtomicReference<>(
            new FakeStore(
                Arrays.asList(
                    ArtEntry.ready(ArtRecord.of("poster", 2, 1, "poster.png"), poster, Paths.get("poster.png")),
                    ArtEntry.failed(ArtRecord.of("broken", 1, 1, "broken.png"), "no such file"))));
        ArtStoreAssetSource source = new ArtStoreAssetSource(store::get);

        assertEquals(Arrays.asList(AssetRef.of("poster", HASH, IMAGE.length)), source.assets());
        assertArrayEquals(IMAGE, source.read(HASH));
    }

    @Test
    @DisplayName("без хранилища набор пуст, а чтение отвечает ошибкой")
    void missingStoreMeansNothing() {
        ArtStoreAssetSource source = new ArtStoreAssetSource(() -> null);

        assertTrue(
            source.assets()
                .isEmpty());
        assertThrows(IOException.class, () -> source.read(HASH));
    }

    private static final class FakeStore implements ArtStore {

        private final List<ArtEntry> entries;

        FakeStore(List<ArtEntry> entries) {
            this.entries = entries;
        }

        @Override
        public String id() {
            return "fake";
        }

        @Override
        public void start() {}

        @Override
        public void reload(Callback callback) {}

        @Override
        public void add(ArtRecord record, Callback callback) {}

        @Override
        public void remove(String name, Callback callback) {}

        @Override
        public List<ArtEntry> entries() {
            return entries;
        }

        @Override
        public ArtEntry entry(String name) {
            return null;
        }

        @Override
        public ArtDefinition definition(String name) {
            return null;
        }

        @Override
        public boolean isPublished(String sha256) {
            return HASH.equals(sha256);
        }

        @Override
        public byte[] content(String sha256) {
            return HASH.equals(sha256) ? IMAGE : null;
        }

        @Override
        public void execute(Runnable task) {
            task.run();
        }

        @Override
        public void stop() {}
    }
}
