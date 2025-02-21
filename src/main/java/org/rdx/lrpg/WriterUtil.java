package org.rdx.lrpg;

import java.util.*;
import java.io.*;

public class WriterUtil {
    public static void writeFile2File(String rFileName, BufferedWriter bw) throws Exception {
        try (InputStream in = WriterUtil.class.getResourceAsStream("/"+rFileName)) {
            if(null == in) {
                Log.info(String.format("%s not found", rFileName));
                return;
            }
            try(InputStreamReader isr = new InputStreamReader(in);
                BufferedReader reader = new BufferedReader(isr)) {
                String ln = reader.readLine();
                while(null != ln) {
                    bw.write(ln);
                    ln = reader.readLine();
                    if(null != ln) {
                        bw.write("\n");
                    }
                }
            }
        }
    }

    public static void checkAndCreateDirs(String path) {
        File outFileDir = new File(path);
        if(!outFileDir.exists()) {
            Log.info(String.format("mkdir %s", path));
            outFileDir.mkdirs();
        }
    }

    public static String[] extractNCC(String src) {
        return extractNCC(src, new String[3]);
    }
    
    public static String[] extractNCC(String src, String[] rst) { // [name, code, comment]
        //x x:x:x x:x x::x
        String[] fields = src.split(":");
        if(null == fields[0] || fields[0].trim().isEmpty()) {
            Log.error("Incorrect translationName definition");
            return null;
        }
        rst[0] = fields[0];
        if(fields.length > 1 && !fields[1].trim().isEmpty()) {
            rst[1] = fields[1];
        }
        if(fields.length > 2) {
            rst[2] = fields[2];
        }
        return rst;
    }
}
