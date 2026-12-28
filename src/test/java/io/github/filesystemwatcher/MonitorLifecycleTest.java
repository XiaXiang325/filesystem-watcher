package io.github.filesystemwatcher;

import io.github.filesystemwatcher.utilities.AwaitilityUtils;
import io.github.filesystemwatcher.utilities.FilesystemUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static io.github.filesystemwatcher.FilesystemEventType.CREATED;

class MonitorLifecycleTest {

    @Test
    void shouldWatchAgainAfterRestart(@TempDir Path directory) {
        //given
        List<FilesystemEvent> receivedEvents = Collections.synchronizedList(new ArrayList<>());
        FilesystemNotifier monitor = FilesystemMonitor.builder()
                .watchedPath(directory)
                .watchedConsumer(receivedEvents::add)
                .build();
        monitor.startWatching();
        monitor.stopWatching();

        //when
        monitor.startWatching();
        try {
            Path file = FilesystemUtils.createFile(directory, "file.txt");

            //then
            AwaitilityUtils.awaitForElement(receivedEvents, FilesystemEvent.of(file, CREATED));
        } finally {
            monitor.stopWatching();
        }
    }

    @Test
    void shouldAllowStopBeforeStart(@TempDir Path directory) {
        FilesystemNotifier monitor = FilesystemMonitor.builder()
                .watchedPath(directory)
                .watchedConsumer(event -> { })
                .build();

        Assertions.assertThatCode(monitor::stopWatching).doesNotThrowAnyException();
    }
}
