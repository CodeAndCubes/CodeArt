package com.mrleonardos.codeart.internal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.mrleonardos.codeart.api.ArtDefinition;
import com.mrleonardos.codeart.api.ArtEntry;
import com.mrleonardos.codeart.api.ArtStore;
import com.mrleonardos.codecore.api.asset.AssetRef;
import com.mrleonardos.codecore.api.asset.AssetSource;

public final class ArtStoreAssetSource implements AssetSource {

    public static final String NAMESPACE = "codeart";

    private final Supplier<ArtStore> store;

    public ArtStoreAssetSource(Supplier<ArtStore> store) {
        this.store = store;
    }

    @Override
    public List<AssetRef> assets() {
        ArtStore active = store.get();
        if (active == null) {
            return Collections.emptyList();
        }
        List<AssetRef> assets = new ArrayList<>();
        for (ArtEntry entry : active.entries()) {
            ArtDefinition definition = entry.definition();
            if (definition != null) {
                assets.add(AssetRef.of(definition.name(), definition.sha256(), definition.byteSize()));
            }
        }
        return assets;
    }

    @Override
    public byte[] read(String sha256) throws IOException {
        ArtStore active = store.get();
        byte[] data = active == null ? null : active.content(sha256);
        if (data == null) {
            throw new IOException("Art store holds no image with sha256 " + sha256);
        }
        return data;
    }
}
