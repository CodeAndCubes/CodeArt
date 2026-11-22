package com.mrleonardos.codeart.common;

import java.util.List;

import com.mrleonardos.codeart.api.ArtDefinition;

/**
 * То, что приходящие пакеты делают на клиенте.
 *
 * <p>
 * Кроме сети сюда же смотрит общая половина мира предметов: творческая вкладка полотен и подсказка
 * спрашивают реестр артов, который живёт только в клиентском jar. Общий код видит этот интерфейс, а не
 * сам реестр.
 */
public interface ClientArtSink {

    /** Сервер прислал порцию манифеста. */
    void manifest(boolean reset, boolean last, List<ArtDefinition> definitions);

    /** Арт появился или обновился. */
    void artAdded(ArtDefinition definition);

    /** Арт снят с сервера. */
    void artRemoved(String name);

    /** Определения для творческой вкладки: всё, что клиент знает на этот момент. */
    List<ArtDefinition> creativeArts();

    /** Определение по имени или {@code null}. */
    ArtDefinition definition(String name);
}
