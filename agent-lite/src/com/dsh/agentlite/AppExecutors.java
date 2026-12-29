// SPDX-License-Identifier: Apache-2.0

package com.dsh.agentlite;

import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Shared low-priority background executor and main-thread dispatcher.
 *
 * <p>Keeps disk I/O (JSON history/memory caches, SharedPreferences warmups, process/keep-alive checks)
 * strictly off the Android UI thread so 120Hz/165Hz frame budgets (6.06ms) are never stalled and
 * low-end devices never suffer main-thread ANRs or GC spikes.
 */
public final class AppExecutors {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(() -> {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
            } catch (Throwable ignored) { }
            r.run();
        }, "agentlite-io");
        t.setDaemon(true);
        return t;
    });

    private AppExecutors() { }

    public static void io(Runnable task) {
        if (task != null) IO.execute(task);
    }

    public static void main(Runnable task) {
        if (task == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN.post(task);
        }
    }
}
