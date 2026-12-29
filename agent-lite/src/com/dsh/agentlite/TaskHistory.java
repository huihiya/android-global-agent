// SPDX-License-Identifier: Apache-2.0

package com.dsh.agentlite;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务记录归档（报告 §4.3.3 / §5.1.3 事后层）。
 * 完成/失败/终止三类终态统一落入 JSONL 档案，支撑事后回查与问责。
 */
public final class TaskHistory {

    public static final class Record {
        public String time, task, result, detail;
        public int steps;
        public String line() {
            return time + "  [" + result + "]  " + task
                    + "\n    " + detail + "（" + steps + " 步）";
        }
    }

    private TaskHistory() { }

    private static File file(Context ctx) {
        return new File(ctx.getExternalFilesDir(null), "task_history.jsonl");
    }

    private static List<Record> sCache;
    private static long sCacheMtime = -1L;
    private static long sCacheLen = -1L;

    private static void invalidateCache() {
        sCache = null;
        sCacheMtime = -1L;
        sCacheLen = -1L;
    }

    public static synchronized void append(Context ctx, String task,
                                           String result, String detail, int steps,
                                           long runId, String commandId) {
        try {
            JSONObject o = new JSONObject();
            o.put("run_id", runId);
            if (commandId != null) o.put("command_id", commandId);
            o.put("time", new java.text.SimpleDateFormat("MM-dd HH:mm:ss",
                    java.util.Locale.US).format(new java.util.Date()));
            o.put("task", task);
            o.put("result", result);
            o.put("detail", detail);
            o.put("steps", steps);
            FileWriter w = new FileWriter(file(ctx), true);
            w.write(o.toString() + "\n");
            w.close();
            invalidateCache();
            SyncClient.onTaskFinished(ctx);   // 终态落档即触发增量上行（内部异步，不阻塞）
        } catch (Exception ignored) { }
    }

    /**
     * 按**写入顺序**返回原始 JSON 行（与 list() 的倒序相反）。
     * 同步模块依赖顺序做游标增量上传，故单独提供，不复用 list()。
     */
    public static synchronized List<String> rawLines(Context ctx) {
        List<String> out = new ArrayList<>();
        try {
            File f = file(ctx);
            if (!f.exists()) return out;
            java.io.BufferedReader r = new java.io.BufferedReader(
                    new java.io.InputStreamReader(new java.io.FileInputStream(f), "UTF-8"));
            String ln;
            while ((ln = r.readLine()) != null) {
                ln = ln.trim();
                if (!ln.isEmpty()) out.add(ln);
            }
            r.close();
        } catch (Exception ignored) { }
        return out;
    }

    /** 全量记录，最新在前（带文件时间戳与长度缓存，避免重复磁盘读取与 JSON 解析）。 */
    public static synchronized List<Record> list(Context ctx) {
        File f = file(ctx);
        if (!f.exists()) {
            invalidateCache();
            return new ArrayList<>();
        }
        long mtime = f.lastModified();
        long len = f.length();
        if (sCache != null && sCacheMtime == mtime && sCacheLen == len) {
            return new ArrayList<>(sCache);
        }
        List<Record> out = new ArrayList<>();
        try {
            byte[] buf = new byte[(int) len];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            int off = 0, n;
            while (off < buf.length && (n = in.read(buf, off, buf.length - off)) > 0) off += n;
            in.close();
            String[] lines = new String(buf, 0, off, "UTF-8").split("\n");
            for (int i = lines.length - 1; i >= 0; i--) {
                String ln = lines[i].trim();
                if (ln.isEmpty()) continue;
                JSONObject o = new JSONObject(ln);
                Record r = new Record();
                r.time = o.optString("time");
                r.task = o.optString("task");
                r.result = o.optString("result");
                r.detail = o.optString("detail");
                r.steps = o.optInt("steps");
                out.add(r);
            }
            sCache = out;
            sCacheMtime = mtime;
            sCacheLen = len;
        } catch (Exception ignored) { }
        return new ArrayList<>(out);
    }

    public static synchronized void clear(Context ctx) {
        invalidateCache();
        try { file(ctx).delete(); } catch (Exception ignored) { }
    }
}
